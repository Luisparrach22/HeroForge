package dao;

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
        Personaje p = new Personaje();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setClaseId(rs.getInt("clase_id"));
        p.setNivel(rs.getInt("nivel"));
        p.setFuerza(rs.getInt("fuerza"));
        p.setAgilidad(rs.getInt("agilidad"));
        p.setInteligencia(rs.getInt("inteligencia"));
        p.setAvatar(rs.getString("avatar"));
        return p;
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
                     SELECT p.* FROM personaje p
                     JOIN clase c ON c.id = p.clase_id
                     WHERE LOWER(p.nombre) LIKE ? OR LOWER(c.nombre) LIKE ?
                     ORDER BY p.nombre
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

    public boolean actualizar(Personaje p) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("""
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
