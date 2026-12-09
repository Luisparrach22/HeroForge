package es.izquierdofp.heroforge.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import javax.swing.table.AbstractTableModel;

public class InventarioTableModel extends AbstractTableModel {

    private final String[] columnas = {"Personaje", "Objeto", "Cantidad", "Equipado"};
    private final IntFunction<String> nombrePersonaje;
    private final IntFunction<String> nombreObjeto;
    private List<Inventario> inventario = new ArrayList<>();

    public InventarioTableModel(IntFunction<String> nombrePersonaje, IntFunction<String> nombreObjeto) {
        this.nombrePersonaje = nombrePersonaje;
        this.nombreObjeto = nombreObjeto;
    }

    @Override
    public int getRowCount() {
        return inventario.size();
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
        Inventario i = inventario.get(fila);
        switch (columna) {
            case 0:
                return nombrePersonaje.apply(i.getPersonajeId());
            case 1:
                return nombreObjeto.apply(i.getObjetoId());
            case 2:
                return i.getCantidad();
            case 3:
                return i.isEquipado() ? "Sí" : "No";
            default:
                return null;
        }
    }

    public void setInventario(List<Inventario> inventario) {
        this.inventario = new ArrayList<>(inventario);
        fireTableDataChanged();
    }

    public Inventario getInventario(int fila) {
        return inventario.get(fila);
    }
}
