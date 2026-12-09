/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.heroforge.modelo;

/**
 *
 * @author 2DAM
 */
public class Inventario {
    private int id;
    private int personajeId;
    private int objetoId;
    private int cantidad;
    private boolean equipado;

    
    public Inventario() {
    }

    public Inventario(int id, int personajeId, int objetoId, int cantidad, boolean equipado) {
        this.id = id;
        this.personajeId = personajeId;
        this.objetoId = objetoId;
        this.cantidad = cantidad;
        this.equipado = equipado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPersonajeId() {
        return personajeId;
    }

    public void setPersonajeId(int personajeId) {
        this.personajeId = personajeId;
    }

    public int getObjetoId() {
        return objetoId;
    }

    public void setObjetoId(int objetoId) {
        this.objetoId = objetoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public boolean isEquipado() {
        return equipado;
    }

    public void setEquipado(boolean equipado) {
        this.equipado = equipado;
    }
}
