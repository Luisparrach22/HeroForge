/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.heroforge.modelo;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author 2DAM
 */
public class PersonajeTableModel extends AbstractTableModel {

    private final String[] columnas = {
        "Nombre", "Clase", "Nivel"
    };

    private List<Personaje> personajes;

    public PersonajeTableModel() {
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
    public Object getValueAt(int fila, int columna) {

        Personaje p = personajes.get(fila);

        switch (columna) {
            case 0:
                return p.getNombre();

            case 1:
                return new Clase(p.getClaseId()).getClase();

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