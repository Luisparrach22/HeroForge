/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.heroforge.modelo;

/**
 *
 * @author 2DAM
 */
public class Personaje {
    private int id;
    private String nombre;
    private int claseId;
    private int nivel;
    private int fuerza;
    private int agilidad;
    private int inteligencia;
    private String avatar;

    public Personaje() {
    }

    public Personaje(int id, String nombre, int claseId, int nivel, int fuerza, int agilidad, int inteligencia, String avatar) {
        this.id = id;
        this.nombre = nombre;
        this.claseId = claseId;
        this.nivel = nivel;
        this.fuerza = fuerza;
        this.agilidad = agilidad;
        this.inteligencia = inteligencia;
        this.avatar = avatar;
    }

    public Personaje(int id, String nombre, int claseId, int nivel, int fuerza, int agilidad, int inteligencia) {
        this(id, nombre, claseId, nivel, fuerza, agilidad, inteligencia, null);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getClaseId() {
        return claseId;
    }

    public void setClaseId(int claseId) {
        this.claseId = claseId;
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public int getFuerza() {
        return fuerza;
    }

    public void setFuerza(int fuerza) {
        this.fuerza = fuerza;
    }

    public int getAgilidad() {
        return agilidad;
    }

    public void setAgilidad(int agilidad) {
        this.agilidad = agilidad;
    }

    public int getInteligencia() {
        return inteligencia;
    }

    public void setInteligencia(int inteligencia) {
        this.inteligencia = inteligencia;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
