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
 * @author 2DAM
 */
public class PersonajeTableModel extends AbstractTableModel {

    private final String[] columnas = {
        "Nombre", "Clase", "Nivel"
    };

    private final IntFunction<String> nombreClase;
    private List<Personaje> personajes;

    public PersonajeTableModel(IntFunction<String> nombreClase) {
        this.nombreClase = nombreClase;
        this.personajes = new ArrayList<>();
    }

    @Override
    public int getRowCount() {
        return personajes.size();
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

        Personaje p = personajes.get(fila);

        switch (columna) {
            case 0:
                return p.getNombre();

            case 1:
                return nombreClase.apply(p.getClaseId());

            case 2:
                return p.getNivel();

            default:
                return null;
        }
    }

    public void setPersonajes(List<Personaje> personajes) {
        this.personajes = new ArrayList<>(personajes);
        fireTableDataChanged();
    }

    public Personaje getPersonaje(int fila) {
        return personajes.get(fila);
    }
}