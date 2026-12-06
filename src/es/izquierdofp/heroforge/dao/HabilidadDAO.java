package es.izquierdofp.heroforge.dao;

import es.izquierdofp.heroforge.datos.DatabaseManager;
import es.izquierdofp.heroforge.modelo.Habilidad;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class HabilidadDAO {

    private static Habilidad mapear(ResultSet rs) throws SQLException {
        return new Habilidad(
                rs.getInt("id"),
                rs.getInt("personaje_id"),
                rs.getString("nombre"),
                rs.getInt("nivel"),
                rs.getString("descripcion"));
    }

    public List<Habilidad> listar() {
        List<Habilidad> lista = new ArrayList<>();
        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM habilidad ORDER BY personaje_id, nombre")) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Habilidad> buscar(String texto) {
        List<Habilidad> lista = new ArrayList<>();
        String patron = "%" + (texto == null ? "" : texto.toLowerCase()) + "%";
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("""
                     SELECT * FROM habilidad
                     WHERE LOWER(nombre) LIKE ? OR LOWER(COALESCE(descripcion, '')) LIKE ?
                     ORDER BY personaje_id, nombre
                     """)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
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

    public List<Habilidad> listarPorPersonaje(int personajeId) {
        List<Habilidad> lista = new ArrayList<>();
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM habilidad WHERE personaje_id = ? ORDER BY nombre")) {
            ps.setInt(1, personajeId);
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

    public Habilidad obtener(int id) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM habilidad WHERE id = ?")) {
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

    
    private boolean cumpleRegla(Connection con, int personajeId, int idExcluido) throws SQLException {
        int nivel;
        try (PreparedStatement ps = con.prepareStatement("SELECT nivel FROM personaje WHERE id = ?")) {
            ps.setInt(1, personajeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                nivel = rs.getInt(1);
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM habilidad WHERE personaje_id = ? AND id <> ?")) {
            ps.setInt(1, personajeId);
            ps.setInt(2, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) + 1 <= nivel;
            }
        }
    }

    public int insertar(Habilidad h) {
        try (Connection con = DatabaseManager.getConnection()) {
            if (!cumpleRegla(con, h.getPersonajeId(), 0)) {
                return -1;
            }
            try (PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO habilidad (personaje_id, nombre, nivel, descripcion)
                    VALUES (?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, h.getPersonajeId());
                ps.setString(2, h.getNombre());
                ps.setInt(3, h.getNivel());
                ps.setString(4, h.getDescripcion());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        h.setId(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean actualizar(Habilidad h) {
        try (Connection con = DatabaseManager.getConnection()) {
            if (!cumpleRegla(con, h.getPersonajeId(), h.getId())) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement("""
                    UPDATE habilidad SET personaje_id = ?, nombre = ?, nivel = ?, descripcion = ?
                    WHERE id = ?
                    """)) {
                ps.setInt(1, h.getPersonajeId());
                ps.setString(2, h.getNombre());
                ps.setInt(3, h.getNivel());
                ps.setString(4, h.getDescripcion());
                ps.setInt(5, h.getId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int id) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM habilidad WHERE id = ?")) {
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
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM habilidad")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
