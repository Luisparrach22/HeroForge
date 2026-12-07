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

    private Habilidad leerHabilidad(ResultSet rs) throws SQLException {
        return new Habilidad(rs.getInt("id"), rs.getInt("personaje_id"), rs.getString("nombre"),
                rs.getInt("nivel"), rs.getString("descripcion"));
    }

    public List<Habilidad> listar() {
        List<Habilidad> lista = new ArrayList<>();
        String sql = "select * from habilidad order by personaje_id, nombre";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(leerHabilidad(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar las habilidades: " + e.getMessage());
        }
        return lista;
    }

    public List<Habilidad> buscar(String texto) {
        List<Habilidad> lista = new ArrayList<>();
        String sql = "select * from habilidad where lower(nombre) like ? or lower(descripcion) like ? "
                + "order by personaje_id, nombre";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String filtro = "%" + texto.toLowerCase() + "%";
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(leerHabilidad(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar habilidades: " + e.getMessage());
        }
        return lista;
    }

    public List<Habilidad> listarPorPersonaje(int personajeId) {
        List<Habilidad> lista = new ArrayList<>();
        String sql = "select * from habilidad where personaje_id = ? order by nombre";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, personajeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(leerHabilidad(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar las habilidades del personaje: " + e.getMessage());
        }
        return lista;
    }

    public Habilidad obtener(int id) {
        Habilidad h = null;
        String sql = "select * from habilidad where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                h = leerHabilidad(rs);
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener la habilidad: " + e.getMessage());
        }
        return h;
    }

    // regla 3: un personaje no puede tener mas habilidades que su nivel
    // idHabilidad es 0 si la habilidad es nueva, si se esta editando no se cuenta
    private boolean cumpleRegla(int personajeId, int idHabilidad) {
        int nivel = 0;
        int habilidades = 0;

        try (Connection con = DatabaseManager.getConnection()) {

            PreparedStatement ps = con.prepareStatement("select nivel from personaje where id = ?");
            ps.setInt(1, personajeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nivel = rs.getInt(1);
            }

            ps = con.prepareStatement("select count(*) from habilidad where personaje_id = ? and id <> ?");
            ps.setInt(1, personajeId);
            ps.setInt(2, idHabilidad);
            rs = ps.executeQuery();
            if (rs.next()) {
                habilidades = rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al comprobar la regla: " + e.getMessage());
            return false;
        }
        return habilidades + 1 <= nivel;
    }

    public int insertar(Habilidad h) {
        if (!cumpleRegla(h.getPersonajeId(), 0)) {
            return -1;
        }

        int id = -1;
        String sql = "insert into habilidad (personaje_id, nombre, nivel, descripcion) values (?, ?, ?, ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, h.getPersonajeId());
            ps.setString(2, h.getNombre());
            ps.setInt(3, h.getNivel());
            ps.setString(4, h.getDescripcion());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                id = rs.getInt(1);
                h.setId(id);
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar la habilidad: " + e.getMessage());
        }
        return id;
    }

    public boolean actualizar(Habilidad h) {
        if (!cumpleRegla(h.getPersonajeId(), h.getId())) {
            return false;
        }

        String sql = "update habilidad set personaje_id = ?, nombre = ?, nivel = ?, descripcion = ? where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, h.getPersonajeId());
            ps.setString(2, h.getNombre());
            ps.setInt(3, h.getNivel());
            ps.setString(4, h.getDescripcion());
            ps.setInt(5, h.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar la habilidad: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "delete from habilidad where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar la habilidad: " + e.getMessage());
            return false;
        }
    }

    public int contar() {
        int total = 0;
        String sql = "select count(*) from habilidad";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                total = rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al contar las habilidades: " + e.getMessage());
        }
        return total;
    }
}
