/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.heroforge.modelo;

/**
 *
 * @author 2DAM
 */
public class Objeto {
    public int  id;
    public String nombre;
    public String tipo;
    public int rareza_id;
    public int peso;
    public int bonus_fuerza;
    public int bonus_agilidad;
    public int bonus_inteligencia;

    public Objeto(int id, String nombre, String tipo, int rareza_id, int peso, int bonus_fuerza, int bonus_agilidad, int bonus_inteligencia) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.rareza_id = rareza_id;
        this.peso = peso;
        this.bonus_fuerza = bonus_fuerza;
        this.bonus_agilidad = bonus_agilidad;
        this.bonus_inteligencia = bonus_inteligencia;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getRareza_id() {
        return rareza_id;
    }

    public void setRareza_id(int rareza_id) {
        this.rareza_id = rareza_id;
    }

    public int getPeso() {
        return peso;
    }

    public void setPeso(int peso) {
        this.peso = peso;
    }

    public int getBonus_fuerza() {
        return bonus_fuerza;
    }

    public void setBonus_fuerza(int bonus_fuerza) {
        this.bonus_fuerza = bonus_fuerza;
    }

    public int getBonus_agilidad() {
        return bonus_agilidad;
    }

    public void setBonus_agilidad(int bonus_agilidad) {
        this.bonus_agilidad = bonus_agilidad;
    }

    public int getBonus_inteligencia() {
        return bonus_inteligencia;
    }

    public void setBonus_inteligencia(int bonus_inteligencia) {
        this.bonus_inteligencia = bonus_inteligencia;
    }
    
    
    
    
}
