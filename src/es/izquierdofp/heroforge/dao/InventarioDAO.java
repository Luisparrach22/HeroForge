package es.izquierdofp.heroforge.dao;

import es.izquierdofp.heroforge.datos.DatabaseManager;
import es.izquierdofp.heroforge.modelo.Inventario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InventarioDAO {

    private static final double EPSILON = 1e-9;

    private static Inventario mapear(ResultSet rs) throws SQLException {
        return new Inventario(
                rs.getInt("id"),
                rs.getInt("personaje_id"),
                rs.getInt("objeto_id"),
                rs.getInt("cantidad"),
                rs.getInt("equipado") == 1);
    }

    private List<Inventario> consultar(String sql, String... params) {
        List<Inventario> lista = new ArrayList<>();
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int k = 0; k < params.length; k++) {
                ps.setString(k + 1, params[k]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Inventario> listar() {
        return consultar("SELECT * FROM inventario ORDER BY personaje_id, objeto_id");
    }

    public List<Inventario> buscar(String texto) {
        String patron = "%" + (texto == null ? "" : texto.toLowerCase()) + "%";
        return consultar("""
                SELECT i.* FROM inventario i
                JOIN personaje p ON p.id = i.personaje_id
                JOIN objeto o ON o.id = i.objeto_id
                WHERE LOWER(p.nombre) LIKE ? OR LOWER(o.nombre) LIKE ?
                ORDER BY i.personaje_id, i.objeto_id
                """, patron, patron);
    }

    public List<Inventario> listarPorPersonaje(int personajeId) {
        return consultar("SELECT * FROM inventario WHERE personaje_id = "
                + personajeId + " ORDER BY objeto_id");
    }

    public List<Inventario> listarPorObjeto(int objetoId) {
        return consultar("SELECT * FROM inventario WHERE objeto_id = "
                + objetoId + " ORDER BY personaje_id");
    }

    public Inventario obtener(int id) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM inventario WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // devuelve null si se puede guardar, si no el mensaje con la regla que falla
    public String validar(Inventario x) {
        try (Connection con = DatabaseManager.getConnection()) {
            return motivoRechazo(con, x, x.getId());
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error de base de datos: " + e.getMessage();
        }
    }

    private String motivoRechazo(Connection con, Inventario x, int idExcluido) throws SQLException {
        // Un personaje no puede tener el mismo objeto en dos filas: para llevar varios se usa cantidad.
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM inventario WHERE personaje_id = ? AND objeto_id = ? AND id <> ?")) {
            ps.setInt(1, x.getPersonajeId());
            ps.setInt(2, x.getObjetoId());
            ps.setInt(3, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return "El personaje ya tiene este objeto en su inventario: cambia la cantidad de esa fila.";
                }
            }
        }

        int fuerza;
        try (PreparedStatement ps = con.prepareStatement("SELECT fuerza FROM personaje WHERE id = ?")) {
            ps.setInt(1, x.getPersonajeId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "El personaje no existe.";
                }
                fuerza = rs.getInt(1);
            }
        }

        String tipo;
        double pesoObjeto;
        try (PreparedStatement ps = con.prepareStatement("SELECT tipo, peso FROM objeto WHERE id = ?")) {
            ps.setInt(1, x.getObjetoId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "El objeto no existe.";
                }
                tipo = rs.getString(1);
                pesoObjeto = rs.getDouble(2);
            }
        }

        // regla del peso: no puede pasar de fuerza x 5
        try (PreparedStatement ps = con.prepareStatement("""
                SELECT COALESCE(SUM(o.peso * i.cantidad), 0)
                FROM inventario i JOIN objeto o ON o.id = i.objeto_id
                WHERE i.personaje_id = ? AND i.id <> ?
                """)) {
            ps.setInt(1, x.getPersonajeId());
            ps.setInt(2, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                double total = rs.next() ? rs.getDouble(1) : 0;
                double nuevoTotal = total + pesoObjeto * x.getCantidad();
                if (nuevoTotal > fuerza * 5 + EPSILON) {
                    return String.format("Demasiado peso: llevaría %.1f kg y con fuerza %d solo puede cargar %d kg.",
                            nuevoTotal, fuerza, fuerza * 5);
                }
            }
        }

        // solo un arma y una armadura equipadas a la vez
        if (x.isEquipado() && ("Arma".equals(tipo) || "Armadura".equals(tipo))) {
            try (PreparedStatement ps = con.prepareStatement("""
                    SELECT o.nombre
                    FROM inventario i JOIN objeto o ON o.id = i.objeto_id
                    WHERE i.personaje_id = ? AND i.equipado = 1 AND o.tipo = ? AND i.id <> ?
                    """)) {
                ps.setInt(1, x.getPersonajeId());
                ps.setString(2, tipo);
                ps.setInt(3, idExcluido);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return "Ya tiene equipada otra " + tipo.toLowerCase() + " (" + rs.getString(1)
                                + "). Desequípala antes de equipar esta.";
                    }
                }
            }
        }
        return null;
    }

    public int insertar(Inventario x) {
        try (Connection con = DatabaseManager.getConnection()) {
            if (motivoRechazo(con, x, 0) != null) {
                return -1;
            }
            try (PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO inventario (personaje_id, objeto_id, cantidad, equipado)
                    VALUES (?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, x.getPersonajeId());
                ps.setInt(2, x.getObjetoId());
                ps.setInt(3, x.getCantidad());
                ps.setInt(4, x.isEquipado() ? 1 : 0);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        x.setId(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean actualizar(Inventario x) {
        try (Connection con = DatabaseManager.getConnection()) {
            if (motivoRechazo(con, x, x.getId()) != null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement("""
                    UPDATE inventario SET personaje_id = ?, objeto_id = ?, cantidad = ?, equipado = ?
                    WHERE id = ?
                    """)) {
                ps.setInt(1, x.getPersonajeId());
                ps.setInt(2, x.getObjetoId());
                ps.setInt(3, x.getCantidad());
                ps.setInt(4, x.isEquipado() ? 1 : 0);
                ps.setInt(5, x.getId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int id) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM inventario WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int contar() {
        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM inventario")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
