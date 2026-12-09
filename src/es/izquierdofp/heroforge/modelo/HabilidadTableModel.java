/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.heroforge.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import javax.swing.table.AbstractTableModel;
/**
 *
 * @author Guille
 */
public class HabilidadTableModel extends AbstractTableModel {

    private final String[] columnas = {"Nombre", "Personaje", "Nivel"};
    private final IntFunction<String> nombrePersonaje;
    private List<Habilidad> habilidades = new ArrayList<>();

    public HabilidadTableModel(IntFunction<String> nombrePersonaje) {
        this.nombrePersonaje = nombrePersonaje;
    }

    @Override
    public int getRowCount() {
        return habilidades.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int columna) {
        return columnas[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return columna == 2 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Habilidad h = habilidades.get(fila);
        switch (columna) {
            case 0:
                return h.getNombre();
            case 1:
                return nombrePersonaje.apply(h.getPersonaje_id());
            case 2:
                return h.getNivel();
            default:
                return null;
        }
    }

    public void setHabilidades(List<Habilidad> habilidades) {
        this.habilidades = new ArrayList<>(habilidades);
        fireTableDataChanged();
    }

    public Habilidad getHabilidad(int fila) {
        return habilidades.get(fila);
    }
}