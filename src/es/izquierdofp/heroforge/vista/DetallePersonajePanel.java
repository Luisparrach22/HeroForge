/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.heroforge.vista;

import es.izquierdofp.heroforge.modelo.Clase;
import es.izquierdofp.heroforge.modelo.Habilidad;
import es.izquierdofp.heroforge.modelo.Inventario;
import es.izquierdofp.heroforge.modelo.Personaje;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;


/**
 *
 * @author Guille
 */
public class DetallePersonajePanel extends JPanel {

    private final JLabel valNombre = new JLabel("-");
    private final JLabel valClase = new JLabel("-");
    private final JLabel valNivel = new JLabel("-");
    private final JLabel valFuerza = new JLabel("-");
    private final JLabel valAgilidad = new JLabel("-");
    private final JLabel valInteligencia = new JLabel("-");

    private final DefaultTableModel modeloHabilidades =
            crearModelo("Habilidad", "Nivel");
    private final DefaultTableModel modeloInventario =
            crearModelo("Objeto", "Cantidad", "Equipado");

    private final JTable tablaHabilidades = new JTable(modeloHabilidades);
    private final JButton botonAnadirHabilidad = new JButton("Añadir");
    private final JButton botonEditarHabilidad = new JButton("Editar");
    private final JButton botonBorrarHabilidad = new JButton("Quitar");
    private List<Habilidad> habilidades = new ArrayList<>();

    public DetallePersonajePanel() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Basic data
        JPanel datos = new JPanel(new GridLayout(0, 2, 10, 5));
        datos.setBorder(BorderFactory.createTitledBorder("Datos"));
        anadirFila(datos, "Nombre:", valNombre);
        anadirFila(datos, "Clase:", valClase);
        anadirFila(datos, "Nivel:", valNivel);
        anadirFila(datos, "Fuerza:", valFuerza);
        anadirFila(datos, "Agilidad:", valAgilidad);
        anadirFila(datos, "Inteligencia:", valInteligencia);
        add(datos, BorderLayout.NORTH);

        // Abilities and inventory
        JPanel listas = new JPanel(new GridLayout(2, 1, 0, 10));
        JPanel panelHabilidades = new JPanel(new BorderLayout());
        panelHabilidades.setBorder(BorderFactory.createTitledBorder("Habilidades"));
        panelHabilidades.add(new JScrollPane(tablaHabilidades), BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(botonAnadirHabilidad);
        botones.add(botonEditarHabilidad);
        botones.add(botonBorrarHabilidad);
        panelHabilidades.add(botones, BorderLayout.SOUTH);
        listas.add(panelHabilidades);
        listas.add(crearTabla("Inventario", modeloInventario));
        add(listas, BorderLayout.CENTER);
    }

    /** Shows a character with its abilities and inventory. A null character clears the panel. */
    public void mostrarPersonaje(Personaje p, String nombreClase, List<Habilidad> habilidades,
            List<Inventario> inventario, IntFunction<String> nombreObjeto) {
        if (p == null) {
            limpiar();
            return;
        }
        valNombre.setText(p.getNombre());
        valClase.setText(nombreClase);
        valNivel.setText(String.valueOf(p.getNivel()));
        valFuerza.setText(String.valueOf(p.getFuerza()));
        valAgilidad.setText(String.valueOf(p.getAgilidad()));
        valInteligencia.setText(String.valueOf(p.getInteligencia()));

        this.habilidades = habilidades;
        modeloHabilidades.setRowCount(0);
        for (Habilidad h : habilidades) {
            modeloHabilidades.addRow(new Object[]{h.getNombre(), h.getNivel(), h.getDescripcion()});
        }

        modeloInventario.setRowCount(0);
        for (Inventario i : inventario) {
            modeloInventario.addRow(new Object[]{
                nombreObjeto.apply(i.getObjetoId()), i.getCantidad(), i.isEquipado() ? "Sí" : "No"
            });
        }
    }

    public void limpiar() {
        valNombre.setText("-");
        valClase.setText("-");
        valNivel.setText("-");
        valFuerza.setText("-");
        valAgilidad.setText("-");
        valInteligencia.setText("-");
        habilidades = new ArrayList<>();
        modeloHabilidades.setRowCount(0);
        modeloInventario.setRowCount(0);
    }

    public JButton getBotonAnadirHabilidad() {
        return botonAnadirHabilidad;
    }

    public JButton getBotonEditarHabilidad() {
        return botonEditarHabilidad;
    }

    public JButton getBotonBorrarHabilidad() {
        return botonBorrarHabilidad;
    }

    public Habilidad getHabilidadSeleccionada() {
        int fila = tablaHabilidades.getSelectedRow();
        if (fila == -1) {
            return null;
        }
        return habilidades.get(fila);
    }

    private void anadirFila(JPanel panel, String etiqueta, JLabel valor) {
        panel.add(new JLabel(etiqueta));
        panel.add(valor);
    }

    private JScrollPane crearTabla(String titulo, DefaultTableModel modelo) {
        JScrollPane scroll = new JScrollPane(new JTable(modelo));
        scroll.setBorder(BorderFactory.createTitledBorder(titulo));
        return scroll;
    }

    private static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }
}
