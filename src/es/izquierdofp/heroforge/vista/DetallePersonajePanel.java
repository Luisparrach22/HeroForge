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
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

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

    private final JTable tablaInventario = new JTable(modeloInventario);
    private List<Inventario> inventarioActual = new ArrayList<>();
    private IntFunction<String> rarezaDeObjeto = id -> null;

    public DetallePersonajePanel() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel datos = new JPanel(new GridLayout(0, 2, 10, 5));
        datos.setBorder(BorderFactory.createTitledBorder("Datos"));
        anadirFila(datos, "Nombre:", valNombre);
        anadirFila(datos, "Clase:", valClase);
        anadirFila(datos, "Nivel:", valNivel);
        anadirFila(datos, "Fuerza:", valFuerza);
        anadirFila(datos, "Agilidad:", valAgilidad);
        anadirFila(datos, "Inteligencia:", valInteligencia);
        add(datos, BorderLayout.NORTH);

        JPanel listas = new JPanel(new GridLayout(2, 1, 0, 10));
        listas.add(crearTabla("Habilidades", modeloHabilidades));
        listas.add(crearTabla("Inventario", tablaInventario));
        add(listas, BorderLayout.CENTER);

        RarezaCellRenderer renderer = new RarezaCellRenderer(
                fila -> fila < inventarioActual.size()
                        ? rarezaDeObjeto.apply(inventarioActual.get(fila).getObjetoId()) : null,
                fila -> fila < inventarioActual.size() && inventarioActual.get(fila).isEquipado());
        TableColumnModel columnas = tablaInventario.getColumnModel();
        for (int c = 0; c < columnas.getColumnCount(); c++) {
            columnas.getColumn(c).setCellRenderer(renderer);
        }
    }

    public void mostrarPersonaje(Personaje p, String nombreClase, List<Habilidad> habilidades,
            List<Inventario> inventario, IntFunction<String> nombreObjeto,
            IntFunction<String> rarezaDeObjeto) {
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

        modeloHabilidades.setRowCount(0);
        for (Habilidad h : habilidades) {
            modeloHabilidades.addRow(new Object[]{h.getNombre(), h.getNivel(), h.getDescripcion()});
        }

        this.rarezaDeObjeto = rarezaDeObjeto;
        this.inventarioActual = new ArrayList<>(inventario);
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
        modeloHabilidades.setRowCount(0);
        modeloInventario.setRowCount(0);
        inventarioActual = new ArrayList<>();
    }

    private void anadirFila(JPanel panel, String etiqueta, JLabel valor) {
        panel.add(new JLabel(etiqueta));
        panel.add(valor);
    }

    private JScrollPane crearTabla(String titulo, DefaultTableModel modelo) {
        return crearTabla(titulo, new JTable(modelo));
    }

    private JScrollPane crearTabla(String titulo, JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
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