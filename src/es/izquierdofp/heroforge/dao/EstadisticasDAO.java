package es.izquierdofp.heroforge.dao;

import es.izquierdofp.heroforge.datos.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class EstadisticasDAO {

    // peso de todo el inventario del personaje (peso del objeto x cantidad)
    public double pesoTotal(int personajeId) {
        double peso = 0;
        String sql = "select sum(o.peso * i.cantidad) from inventario i "
                + "join objeto o on o.id = i.objeto_id "
                + "where i.personaje_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, personajeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                peso = rs.getDouble(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al calcular el peso: " + e.getMessage());
        }
        return peso;
    }

    // devuelve fuerza, agilidad e inteligencia sumando los bonus de los objetos equipados
    public int[] atributosTotales(int personajeId) {
        int[] total = new int[3];
        String sql = "select p.fuerza + coalesce(sum(o.bonus_fuerza), 0), "
                + "p.agilidad + coalesce(sum(o.bonus_agilidad), 0), "
                + "p.inteligencia + coalesce(sum(o.bonus_inteligencia), 0) "
                + "from personaje p "
                + "left join inventario i on i.personaje_id = p.id and i.equipado = 1 "
                + "left join objeto o on o.id = i.objeto_id "
                + "where p.id = ? "
                + "group by p.id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, personajeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total[0] = rs.getInt(1);
                total[1] = rs.getInt(2);
                total[2] = rs.getInt(3);
            }

        } catch (SQLException e) {
            System.out.println("Error al calcular los atributos: " + e.getMessage());
        }
        return total;
    }

    // cuantos objetos hay de cada rareza
    public Map<String, Integer> objetosPorRareza() {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        String sql = "select r.nombre, count(o.id) from rareza r "
                + "left join objeto o on o.rareza_id = r.id "
                + "group by r.id, r.nombre "
                + "order by r.id";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                mapa.put(rs.getString(1), rs.getInt(2));
            }

        } catch (SQLException e) {
            System.out.println("Error al contar objetos por rareza: " + e.getMessage());
        }
        return mapa;
    }
}
