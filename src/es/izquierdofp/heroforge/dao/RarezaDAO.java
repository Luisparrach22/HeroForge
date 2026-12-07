package es.izquierdofp.heroforge.dao;

import es.izquierdofp.heroforge.datos.DatabaseManager;
import es.izquierdofp.heroforge.modelo.Rareza;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RarezaDAO {

    public List<Rareza> listar() {
        List<Rareza> lista = new ArrayList<>();
        String sql = "select * from rareza order by id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Rareza r = new Rareza(rs.getInt("id"), rs.getString("nombre"));
                lista.add(r);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar las rarezas: " + e.getMessage());
        }
        return lista;
    }

    public List<Rareza> buscar(String texto) {
        List<Rareza> lista = new ArrayList<>();
        String sql = "select * from rareza where lower(nombre) like ? order by id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + texto.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Rareza r = new Rareza(rs.getInt("id"), rs.getString("nombre"));
                lista.add(r);
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar rarezas: " + e.getMessage());
        }
        return lista;
    }

    public Rareza obtener(int id) {
        Rareza r = null;
        String sql = "select * from rareza where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                r = new Rareza(rs.getInt("id"), rs.getString("nombre"));
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener la rareza: " + e.getMessage());
        }
        return r;
    }

    public int insertar(Rareza r) {
        int id = -1;
        String sql = "insert into rareza (nombre) values (?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, r.getNombre());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                id = rs.getInt(1);
                r.setId(id);
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar la rareza: " + e.getMessage());
        }
        return id;
    }

    public boolean actualizar(Rareza r) {
        String sql = "update rareza set nombre = ? where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, r.getNombre());
            ps.setInt(2, r.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar la rareza: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "delete from rareza where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar la rareza: " + e.getMessage());
            return false;
        }
    }

    // cuantos objetos tienen esta rareza (para no borrarla si se esta usando)
    public int contarUsos(int id) {
        int total = 0;
        String sql = "select count(*) from objeto where rareza_id = ?";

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
        String sql = "select count(*) from rareza";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                total = rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al contar las rarezas: " + e.getMessage());
        }
        return total;
    }
}
