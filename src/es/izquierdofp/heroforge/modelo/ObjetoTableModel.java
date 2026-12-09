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
public class ObjetoTableModel extends AbstractTableModel {

    private final String[] columnas = {"Nombre", "Tipo", "Rareza", "Peso"};
    private final IntFunction<String> nombreRareza;
    private List<Objeto> objetos = new ArrayList<>();

    public ObjetoTableModel(IntFunction<String> nombreRareza) {
        this.nombreRareza = nombreRareza;
    }

    @Override
    public int getRowCount() {
        return objetos.size();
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
        return columna == 3 ? Double.class : String.class;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Objeto o = objetos.get(fila);
        switch (columna) {
            case 0:
                return o.getNombre();
            case 1:
                return o.getTipo();
            case 2:
                return nombreRareza.apply(o.getRarezaId());
            case 3:
                return o.getPeso();
            default:
                return null;
        }
    }

    public void setObjetos(List<Objeto> objetos) {
        this.objetos = new ArrayList<>(objetos);
        fireTableDataChanged();
    }

    public Objeto getObjeto(int fila) {
        return objetos.get(fila);
    }
}
