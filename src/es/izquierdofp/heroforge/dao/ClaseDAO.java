package es.izquierdofp.heroforge.dao;

import es.izquierdofp.heroforge.datos.DatabaseManager;
import es.izquierdofp.heroforge.modelo.Clase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClaseDAO {

    public List<Clase> listar() {
        List<Clase> lista = new ArrayList<>();
        String sql = "select * from clase order by id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Clase c = new Clase(rs.getInt("id"), rs.getString("nombre"));
                lista.add(c);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar las clases: " + e.getMessage());
        }
        return lista;
    }

    public List<Clase> buscar(String texto) {
        List<Clase> lista = new ArrayList<>();
        String sql = "select * from clase where lower(nombre) like ? order by id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + texto.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Clase c = new Clase(rs.getInt("id"), rs.getString("nombre"));
                lista.add(c);
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar clases: " + e.getMessage());
        }
        return lista;
    }

    public Clase obtener(int id) {
        Clase c = null;
        String sql = "select * from clase where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                c = new Clase(rs.getInt("id"), rs.getString("nombre"));
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener la clase: " + e.getMessage());
        }
        return c;
    }

    public int insertar(Clase c) {
        int id = -1;
        String sql = "insert into clase (nombre) values (?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getNombre());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                id = rs.getInt(1);
                c.setId(id);
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar la clase: " + e.getMessage());
        }
        return id;
    }

    public boolean actualizar(Clase c) {
        String sql = "update clase set nombre = ? where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getNombre());
            ps.setInt(2, c.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar la clase: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "delete from clase where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar la clase: " + e.getMessage());
            return false;
        }
    }

    // cuantos personajes tienen esta clase (para no borrarla si se esta usando)
    public int contarUsos(int id) {
        int total = 0;
        String sql = "select count(*) from personaje where clase_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al contar los usos: " + e.getMessage());
        }
        return total;
    }

    public int contar() {
        int total = 0;
        String sql = "select count(*) from clase";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                total = rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al contar las clases: " + e.getMessage());
        }
        return total;
    }
}
