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

    private Personaje leerPersonaje(ResultSet rs) throws SQLException {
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
        String sql = "select * from personaje order by nombre";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(leerPersonaje(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar los personajes: " + e.getMessage());
        }
        return lista;
    }

    public List<Personaje> buscar(String texto) {
        List<Personaje> lista = new ArrayList<>();
        String sql = "select * from personaje where lower(nombre) like ? order by nombre";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + texto.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(leerPersonaje(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar personajes: " + e.getMessage());
        }
        return lista;
    }

    public Personaje obtener(int id) {
        Personaje p = null;
        String sql = "select * from personaje where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                p = leerPersonaje(rs);
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener el personaje: " + e.getMessage());
        }
        return p;
    }

    public int insertar(Personaje p) {
        int id = -1;
        String sql = "insert into personaje (nombre, clase_id, nivel, fuerza, agilidad, inteligencia, avatar) "
                + "values (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNombre());
            ps.setInt(2, p.getClaseId());
            ps.setInt(3, p.getNivel());
            ps.setInt(4, p.getFuerza());
            ps.setInt(5, p.getAgilidad());
            ps.setInt(6, p.getInteligencia());
            ps.setString(7, p.getAvatar());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                id = rs.getInt(1);
                p.setId(id);
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar el personaje: " + e.getMessage());
        }
        return id;
    }

    // comprueba las reglas al editar un personaje
    // regla 1: el peso del inventario no puede pasar de fuerza x 5
    // regla 3: no puede tener mas habilidades que su nivel
    // devuelve null si esta bien o el mensaje de error
    public String validar(Personaje p) {
        if (p.getId() == 0) {
            return null; // si es nuevo no tiene inventario ni habilidades
        }

        String sqlPeso = "select sum(o.peso * i.cantidad) from inventario i "
                + "join objeto o on o.id = i.objeto_id "
                + "where i.personaje_id = ?";
        String sqlHabilidades = "select count(*) from habilidad where personaje_id = ?";

        try (Connection con = DatabaseManager.getConnection()) {

            PreparedStatement ps = con.prepareStatement(sqlPeso);
            ps.setInt(1, p.getId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double peso = rs.getDouble(1);
                int maximo = p.getFuerza() * 5;
                if (peso > maximo) {
                    return "El inventario pesa " + peso + " kg y con fuerza " + p.getFuerza()
                            + " solo puede llevar " + maximo + " kg";
                }
            }

            ps = con.prepareStatement(sqlHabilidades);
            ps.setInt(1, p.getId());
            rs = ps.executeQuery();
            if (rs.next()) {
                int habilidades = rs.getInt(1);
                if (habilidades > p.getNivel()) {
                    return "Tiene " + habilidades + " habilidades y con nivel " + p.getNivel()
                            + " solo puede tener " + p.getNivel();
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al validar el personaje: " + e.getMessage());
        }
        return null;
    }

    public boolean actualizar(Personaje p) {
        if (validar(p) != null) {
            return false;
        }

        String sql = "update personaje set nombre = ?, clase_id = ?, nivel = ?, fuerza = ?, "
                + "agilidad = ?, inteligencia = ?, avatar = ? where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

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
            System.out.println("Error al actualizar el personaje: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "delete from personaje where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar el personaje: " + e.getMessage());
            return false;
        }
    }

    public int contar() {
        int total = 0;
        String sql = "select count(*) from personaje";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                total = rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al contar los personajes: " + e.getMessage());
        }
        return total;
    }
}
