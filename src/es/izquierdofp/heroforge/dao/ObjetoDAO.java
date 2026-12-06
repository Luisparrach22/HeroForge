package es.izquierdofp.heroforge.dao;

import es.izquierdofp.heroforge.datos.DatabaseManager;
import es.izquierdofp.heroforge.modelo.Objeto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ObjetoDAO {

    private static Objeto mapear(ResultSet rs) throws SQLException {
        return new Objeto(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("tipo"),
                rs.getInt("rareza_id"),
                rs.getDouble("peso"),
                rs.getInt("bonus_fuerza"),
                rs.getInt("bonus_agilidad"),
                rs.getInt("bonus_inteligencia"));
    }

    public List<Objeto> listar() {
        List<Objeto> lista = new ArrayList<>();
        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM objeto ORDER BY nombre")) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Objeto> buscar(String texto) {
        List<Objeto> lista = new ArrayList<>();
        String patron = "%" + (texto == null ? "" : texto.toLowerCase()) + "%";
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("""
                     SELECT * FROM objeto
                     WHERE LOWER(nombre) LIKE ? OR LOWER(tipo) LIKE ?
                     ORDER BY nombre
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

    public Objeto obtener(int id) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM objeto WHERE id = ?")) {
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

    public int insertar(Objeto o) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("""
                     INSERT INTO objeto (nombre, tipo, rareza_id, peso, bonus_fuerza, bonus_agilidad, bonus_inteligencia)
                     VALUES (?, ?, ?, ?, ?, ?, ?)
                     """, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getNombre());
            ps.setString(2, o.getTipo());
            ps.setInt(3, o.getRarezaId());
            ps.setDouble(4, o.getPeso());
            ps.setInt(5, o.getBonusFuerza());
            ps.setInt(6, o.getBonusAgilidad());
            ps.setInt(7, o.getBonusInteligencia());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    o.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean existeNombre(String nombre, int idExcluido) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM objeto WHERE LOWER(nombre) = LOWER(?) AND id <> ?")) {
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

    public boolean actualizar(Objeto o) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("""
                     UPDATE objeto SET nombre = ?, tipo = ?, rareza_id = ?, peso = ?,
                            bonus_fuerza = ?, bonus_agilidad = ?, bonus_inteligencia = ?
                     WHERE id = ?
                     """)) {
            ps.setString(1, o.getNombre());
            ps.setString(2, o.getTipo());
            ps.setInt(3, o.getRarezaId());
            ps.setDouble(4, o.getPeso());
            ps.setInt(5, o.getBonusFuerza());
            ps.setInt(6, o.getBonusAgilidad());
            ps.setInt(7, o.getBonusInteligencia());
            ps.setInt(8, o.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int id) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM objeto WHERE id = ?")) {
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
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM objeto")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
