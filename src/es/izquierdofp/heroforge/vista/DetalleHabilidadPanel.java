/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.modelo.Habilidad;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
/**
 *
 * @author Guille
 */
public class DetalleHabilidadPanel extends JPanel {

    private final JLabel valNombre = new JLabel("-");
    private final JLabel valPersonaje = new JLabel("-");
    private final JLabel valNivel = new JLabel("-");
    private final JTextArea txtDescripcion = new JTextArea(5, 20);

    public DetalleHabilidadPanel() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel datos = new JPanel(new GridLayout(0, 2, 10, 5));
        datos.setBorder(BorderFactory.createTitledBorder("Datos"));
        datos.add(new JLabel("Nombre:"));
        datos.add(valNombre);
        datos.add(new JLabel("Personaje:"));
        datos.add(valPersonaje);
        datos.add(new JLabel("Nivel:"));
        datos.add(valNivel);
        add(datos, BorderLayout.NORTH);

        txtDescripcion.setEditable(false);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(txtDescripcion);
        scroll.setBorder(BorderFactory.createTitledBorder("Descripción"));
        add(scroll, BorderLayout.CENTER);
    }

    /** Shows an ability. A null ability clears the panel. */
    public void mostrarHabilidad(Habilidad h, String nombrePersonaje) {
        if (h == null) {
            limpiar();
            return;
        }
        valNombre.setText(h.getNombre());
        valPersonaje.setText(nombrePersonaje);
        valNivel.setText(String.valueOf(h.getNivel()));
        txtDescripcion.setText(h.getDescripcion());
        txtDescripcion.setCaretPosition(0);
    }

    public void limpiar() {
        valNombre.setText("-");
        valPersonaje.setText("-");
        valNivel.setText("-");
        txtDescripcion.setText("");
    }
}