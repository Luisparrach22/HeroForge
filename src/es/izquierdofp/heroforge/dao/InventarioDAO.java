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

    private Inventario leerInventario(ResultSet rs) throws SQLException {
        Inventario i = new Inventario();
        i.setId(rs.getInt("id"));
        i.setPersonajeId(rs.getInt("personaje_id"));
        i.setObjetoId(rs.getInt("objeto_id"));
        i.setCantidad(rs.getInt("cantidad"));
        i.setEquipado(rs.getInt("equipado") == 1);
        return i;
    }

    public List<Inventario> listar() {
        List<Inventario> lista = new ArrayList<>();
        String sql = "select * from inventario order by personaje_id, objeto_id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(leerInventario(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar el inventario: " + e.getMessage());
        }
        return lista;
    }

    // busca por el nombre del personaje o del objeto
    public List<Inventario> buscar(String texto) {
        List<Inventario> lista = new ArrayList<>();
        String sql = "select i.* from inventario i "
                + "join personaje p on p.id = i.personaje_id "
                + "join objeto o on o.id = i.objeto_id "
                + "where lower(p.nombre) like ? or lower(o.nombre) like ? "
                + "order by i.personaje_id, i.objeto_id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String filtro = "%" + texto.toLowerCase() + "%";
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(leerInventario(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar en el inventario: " + e.getMessage());
        }
        return lista;
    }

    public List<Inventario> listarPorPersonaje(int personajeId) {
        List<Inventario> lista = new ArrayList<>();
        String sql = "select * from inventario where personaje_id = ? order by objeto_id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, personajeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(leerInventario(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar el inventario del personaje: " + e.getMessage());
        }
        return lista;
    }

    public List<Inventario> listarPorObjeto(int objetoId) {
        List<Inventario> lista = new ArrayList<>();
        String sql = "select * from inventario where objeto_id = ? order by personaje_id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, objetoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(leerInventario(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar el inventario del objeto: " + e.getMessage());
        }
        return lista;
    }

    public Inventario obtener(int id) {
        Inventario i = null;
        String sql = "select * from inventario where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                i = leerInventario(rs);
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener el inventario: " + e.getMessage());
        }
        return i;
    }

    // comprueba las reglas antes de guardar
    // regla 1: el peso total no puede pasar de fuerza x 5
    // regla 2: solo puede tener equipada un arma y una armadura
    // devuelve null si esta bien o el mensaje de error
    public String validar(Inventario inv) {
        int fuerza = 0;
        String tipo = "";
        double pesoObjeto = 0;
        double pesoActual = 0;

        try (Connection con = DatabaseManager.getConnection()) {

            PreparedStatement ps = con.prepareStatement("select fuerza from personaje where id = ?");
            ps.setInt(1, inv.getPersonajeId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                fuerza = rs.getInt(1);
            }

            ps = con.prepareStatement("select tipo, peso from objeto where id = ?");
            ps.setInt(1, inv.getObjetoId());
            rs = ps.executeQuery();
            if (rs.next()) {
                tipo = rs.getString(1);
                pesoObjeto = rs.getDouble(2);
            }

            // peso que ya lleva sin contar esta fila (por si se esta editando)
            ps = con.prepareStatement("select sum(o.peso * i.cantidad) from inventario i "
                    + "join objeto o on o.id = i.objeto_id "
                    + "where i.personaje_id = ? and i.id <> ?");
            ps.setInt(1, inv.getPersonajeId());
            ps.setInt(2, inv.getId());
            rs = ps.executeQuery();
            if (rs.next()) {
                pesoActual = rs.getDouble(1);
            }

            double pesoNuevo = pesoActual + pesoObjeto * inv.getCantidad();
            int maximo = fuerza * 5;
            if (pesoNuevo > maximo) {
                return "Demasiado peso: llevaria " + pesoNuevo + " kg y con fuerza " + fuerza
                        + " solo puede llevar " + maximo + " kg";
            }

            if (inv.isEquipado() && (tipo.equals("Arma") || tipo.equals("Armadura"))) {
                ps = con.prepareStatement("select o.nombre from inventario i "
                        + "join objeto o on o.id = i.objeto_id "
                        + "where i.personaje_id = ? and i.equipado = 1 and o.tipo = ? and i.id <> ?");
                ps.setInt(1, inv.getPersonajeId());
                ps.setString(2, tipo);
                ps.setInt(3, inv.getId());
                rs = ps.executeQuery();
                if (rs.next()) {
                    return "Ya tiene equipado otro objeto de tipo " + tipo + " (" + rs.getString(1) + ")";
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al validar el inventario: " + e.getMessage());
        }
        return null;
    }

    public int insertar(Inventario inv) {
        if (validar(inv) != null) {
            return -1;
        }

        int id = -1;
        String sql = "insert into inventario (personaje_id, objeto_id, cantidad, equipado) values (?, ?, ?, ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, inv.getPersonajeId());
            ps.setInt(2, inv.getObjetoId());
            ps.setInt(3, inv.getCantidad());
            if (inv.isEquipado()) {
                ps.setInt(4, 1);
            } else {
                ps.setInt(4, 0);
            }
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                id = rs.getInt(1);
                inv.setId(id);
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar en el inventario: " + e.getMessage());
        }
        return id;
    }

    public boolean actualizar(Inventario inv) {
        if (validar(inv) != null) {
            return false;
        }

        String sql = "update inventario set personaje_id = ?, objeto_id = ?, cantidad = ?, equipado = ? where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, inv.getPersonajeId());
            ps.setInt(2, inv.getObjetoId());
            ps.setInt(3, inv.getCantidad());
            if (inv.isEquipado()) {
                ps.setInt(4, 1);
            } else {
                ps.setInt(4, 0);
            }
            ps.setInt(5, inv.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar el inventario: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "delete from inventario where id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar del inventario: " + e.getMessage());
            return false;
        }
    }

    public int contar() {
        int total = 0;
        String sql = "select count(*) from inventario";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                total = rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al contar el inventario: " + e.getMessage());
        }
        return total;
    }
}
