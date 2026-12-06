package es.izquierdofp.heroforge.dao;

import es.izquierdofp.heroforge.datos.DatabaseManager;
import es.izquierdofp.heroforge.modelo.Personaje;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PersonajeDAO {

    private static Personaje mapear(ResultSet rs) throws SQLException {
        return new Personaje(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getInt("clase_id"),
                rs.getInt("nivel"),
                rs.getInt("fuerza"),
                rs.getInt("agilidad"),
                rs.getInt("inteligencia"),
                rs.getString("avatar"));
    }

    public List<Personaje> listar() {
        List<Personaje> lista = new ArrayList<>();
        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM personaje ORDER BY nombre")) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Personaje> buscar(String texto) {
        List<Personaje> lista = new ArrayList<>();
        String patron = "%" + (texto == null ? "" : texto.toLowerCase()) + "%";
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("""
                     SELECT * FROM personaje
                     WHERE LOWER(nombre) LIKE ?
                     ORDER BY nombre
                     """)) {
            ps.setString(1, patron);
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

    public Personaje obtener(int id) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM personaje WHERE id = ?")) {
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

    public int insertar(Personaje p) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("""
                     INSERT INTO personaje (nombre, clase_id, nivel, fuerza, agilidad, inteligencia, avatar)
                     VALUES (?, ?, ?, ?, ?, ?, ?)
                     """, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setInt(2, p.getClaseId());
            ps.setInt(3, p.getNivel());
            ps.setInt(4, p.getFuerza());
            ps.setInt(5, p.getAgilidad());
            ps.setInt(6, p.getInteligencia());
            ps.setString(7, p.getAvatar());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    p.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Al cambiar fuerza o nivel hay que seguir cumpliendo las reglas:
     * Regla 1: peso total del inventario <= fuerza x 5.
     * Regla 3: nº de habilidades <= nivel.
     */
    private String motivoRechazo(Connection con, Personaje p) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("""
                SELECT COALESCE(SUM(o.peso * i.cantidad), 0)
                FROM inventario i JOIN objeto o ON o.id = i.objeto_id
                WHERE i.personaje_id = ?
                """)) {
            ps.setInt(1, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                double peso = rs.next() ? rs.getDouble(1) : 0;
                if (peso > p.getFuerza() * 5 + 1e-9) {
                    return String.format("Su inventario pesa %.1f kg y con fuerza %d solo puede cargar %d kg.",
                            peso, p.getFuerza(), p.getFuerza() * 5);
                }
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM habilidad WHERE personaje_id = ?")) {
            ps.setInt(1, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                int n = rs.next() ? rs.getInt(1) : 0;
                if (n > p.getNivel()) {
                    return "Tiene " + n + " habilidades y con nivel " + p.getNivel()
                            + " solo puede tener " + p.getNivel() + ".";
                }
            }
        }
        return null;
    }

    public String validar(Personaje p) {
        if (p.getId() <= 0) {
            return null; // si es nuevo todavia no tiene nada que comprobar
        }
        try (Connection con = DatabaseManager.getConnection()) {
            return motivoRechazo(con, p);
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error de base de datos: " + e.getMessage();
        }
    }

    public boolean existeNombre(String nombre, int idExcluido) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM personaje WHERE LOWER(nombre) = LOWER(?) AND id <> ?")) {
            ps.setString(1, nombre);
            ps.setInt(2, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Personaje p) {
        try (Connection con = DatabaseManager.getConnection()) {
            if (motivoRechazo(con, p) != null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement("""
                    UPDATE personaje SET nombre = ?, clase_id = ?, nivel = ?, fuerza = ?,
                           agilidad = ?, inteligencia = ?, avatar = ?
                    WHERE id = ?
                    """)) {
                ps.setString(1, p.getNombre());
                ps.setInt(2, p.getClaseId());
                ps.setInt(3, p.getNivel());
                ps.setInt(4, p.getFuerza());
                ps.setInt(5, p.getAgilidad());
                ps.setInt(6, p.getInteligencia());
                ps.setString(7, p.getAvatar());
                ps.setInt(8, p.getId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int id) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM personaje WHERE id = ?")) {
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
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM personaje")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
