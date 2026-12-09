/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.modelo.Objeto;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 *
 * @author Guille
 */
public class DetalleObjetoPanel extends JPanel {

    private final JLabel valNombre = new JLabel("-");
    private final JLabel valTipo = new JLabel("-");
    private final JLabel valRareza = new JLabel("-");
    private final JLabel valPeso = new JLabel("-");
    private final JLabel valBonusFuerza = new JLabel("-");
    private final JLabel valBonusAgilidad = new JLabel("-");
    private final JLabel valBonusInteligencia = new JLabel("-");

    public DetalleObjetoPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Basic data
        JPanel datos = new JPanel(new GridLayout(0, 2, 10, 5));
        datos.setBorder(BorderFactory.createTitledBorder("Datos"));
        anadirFila(datos, "Nombre:", valNombre);
        anadirFila(datos, "Tipo:", valTipo);
        anadirFila(datos, "Rareza:", valRareza);
        anadirFila(datos, "Peso:", valPeso);

        // Stat bonuses
        JPanel bonus = new JPanel(new GridLayout(0, 2, 10, 5));
        bonus.setBorder(BorderFactory.createTitledBorder("Bonificaciones"));
        anadirFila(bonus, "Fuerza:", valBonusFuerza);
        anadirFila(bonus, "Agilidad:", valBonusAgilidad);
        anadirFila(bonus, "Inteligencia:", valBonusInteligencia);

        JPanel contenido = new JPanel(new GridLayout(2, 1, 0, 10));
        contenido.add(datos);
        contenido.add(bonus);
        add(contenido, BorderLayout.NORTH);
    }

    /** Shows an object. A null object clears the panel. */
    public void mostrarObjeto(Objeto o) {
        if (o == null) {
            limpiar();
            return;
        }
        valNombre.setText(o.getNombre());
        valTipo.setText(o.getTipo());
        valRareza.setText(String.valueOf(o.getRareza_id())); // later: the rarity name
        valPeso.setText(String.valueOf(o.getPeso()));
        valBonusFuerza.setText(formatearBonus(o.getBonus_fuerza()));
        valBonusAgilidad.setText(formatearBonus(o.getBonus_agilidad()));
        valBonusInteligencia.setText(formatearBonus(o.getBonus_inteligencia()));
    }

    public void limpiar() {
        valNombre.setText("-");
        valTipo.setText("-");
        valRareza.setText("-");
        valPeso.setText("-");
        valBonusFuerza.setText("-");
        valBonusAgilidad.setText("-");
        valBonusInteligencia.setText("-");
    }

    /** Positive bonuses get a "+" sign (e.g. +3); zero and negatives are shown as they are. */
    private String formatearBonus(int valor) {
        return valor > 0 ? "+" + valor : String.valueOf(valor);
    }

    private void anadirFila(JPanel panel, String etiqueta, JLabel valor) {
        panel.add(new JLabel(etiqueta));
        panel.add(valor);
    }
}
