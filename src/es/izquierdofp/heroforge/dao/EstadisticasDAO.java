package es.izquierdofp.heroforge.dao;

import es.izquierdofp.heroforge.datos.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class EstadisticasDAO {

    /** Suma de peso x cantidad de todo el inventario del personaje. */
    public double pesoTotal(int personajeId) {
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("""
                     SELECT COALESCE(SUM(o.peso * i.cantidad), 0)
                     FROM inventario i JOIN objeto o ON o.id = i.objeto_id
                     WHERE i.personaje_id = ?
                     """)) {
            ps.setInt(1, personajeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /** {fuerza, agilidad, inteligencia} del personaje más los bonus de sus objetos equipados. */
    public int[] atributosTotales(int personajeId) {
        int[] total = {0, 0, 0};
        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("""
                     SELECT p.fuerza + COALESCE(SUM(o.bonus_fuerza), 0),
                            p.agilidad + COALESCE(SUM(o.bonus_agilidad), 0),
                            p.inteligencia + COALESCE(SUM(o.bonus_inteligencia), 0)
                     FROM personaje p
                     LEFT JOIN inventario i ON i.personaje_id = p.id AND i.equipado = 1
                     LEFT JOIN objeto o ON o.id = i.objeto_id
                     WHERE p.id = ?
                     GROUP BY p.id
                     """)) {
            ps.setInt(1, personajeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total[0] = rs.getInt(1);
                    total[1] = rs.getInt(2);
                    total[2] = rs.getInt(3);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }

    /** Nombre de la rareza -> nº de objetos del catálogo, en orden de id de rareza. */
    public Map<String, Integer> objetosPorRareza() {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("""
                     SELECT r.nombre, COUNT(o.id)
                     FROM rareza r LEFT JOIN objeto o ON o.rareza_id = r.id
                     GROUP BY r.id, r.nombre
                     ORDER BY r.id
                     """)) {
            while (rs.next()) {
                mapa.put(rs.getString(1), rs.getInt(2));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mapa;
    }
}
