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

    private Objeto leerObjeto(ResultSet rs) throws SQLException {
        Objeto o = new Objeto();
        o.setId(rs.getInt("id"));
        o.setNombre(rs.getString("nombre"));
        o.setTipo(rs.getString("tipo"));
        o.setRarezaId(rs.getInt("rareza_id"));
        o.setPeso(rs.getDouble("peso"));
        o.setBonusFuerza(rs.getInt("bonus_fuerza"));
        o.setBonusAgilidad(rs.getInt("bonus_agilidad"));
        o.setBonusInteligencia(rs.getInt("bonus_inteligencia"));
        return o;
    }

    public List<Objeto> listar() {
        List<Objeto> lista = new ArrayList<>();
        String sql = "select * from objeto order by nombre";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(leerObjeto(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar los objetos: " + e.getMessage());
        }
        return lista;
    }

    public List<Objeto> buscar(String texto) {
        List<Objeto> lista = new ArrayList<>();
        String sql = "select * from objeto where lower(nombre) like ? or lower(tipo) like ? order by nombre";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String filtro = "%" + texto.toLowerCase() + "%";
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(leerObjeto(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar objetos: " + e.getMessage());
        }
        return lista;
    }

    public Objeto obtener(int id) {
        Objeto o = null;
        String sql = "select * from objeto where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                o = leerObjeto(rs);
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener el objeto: " + e.getMessage());
        }
        return o;
    }

    public int insertar(Objeto o) {
        int id = -1;
        String sql = "insert into objeto (nombre, tipo, rareza_id, peso, bonus_fuerza, bonus_agilidad, bonus_inteligencia) "
                + "values (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, o.getNombre());
            ps.setString(2, o.getTipo());
            ps.setInt(3, o.getRarezaId());
            ps.setDouble(4, o.getPeso());
            ps.setInt(5, o.getBonusFuerza());
            ps.setInt(6, o.getBonusAgilidad());
            ps.setInt(7, o.getBonusInteligencia());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                id = rs.getInt(1);
                o.setId(id);
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar el objeto: " + e.getMessage());
        }
        return id;
    }

    public boolean actualizar(Objeto o) {
        String sql = "update objeto set nombre = ?, tipo = ?, rareza_id = ?, peso = ?, "
                + "bonus_fuerza = ?, bonus_agilidad = ?, bonus_inteligencia = ? where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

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
            System.out.println("Error al actualizar el objeto: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "delete from objeto where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar el objeto: " + e.getMessage());
            return false;
        }
    }

    public int contar() {
        int total = 0;
        String sql = "select count(*) from objeto";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                total = rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al contar los objetos: " + e.getMessage());
        }
        return total;
    }
}
