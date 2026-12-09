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
    private int id;
    private String nombre;
    private String tipo;
    private int rarezaId;
    private double peso;
    private int bonusFuerza;
    private int bonusAgilidad;
    private int bonusInteligencia;

    public Objeto() {
    }

    public Objeto(int id, String nombre, String tipo, int rarezaId, double peso, int bonusFuerza, int bonusAgilidad, int bonusInteligencia) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.rarezaId = rarezaId;
        this.peso = peso;
        this.bonusFuerza = bonusFuerza;
        this.bonusAgilidad = bonusAgilidad;
        this.bonusInteligencia = bonusInteligencia;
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

    public int getRarezaId() {
        return rarezaId;
    }

    public void setRarezaId(int rarezaId) {
        this.rarezaId = rarezaId;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public int getBonusFuerza() {
        return bonusFuerza;
    }

    public void setBonusFuerza(int bonusFuerza) {
        this.bonusFuerza = bonusFuerza;
    }

    public int getBonusAgilidad() {
        return bonusAgilidad;
    }

    public void setBonusAgilidad(int bonusAgilidad) {
        this.bonusAgilidad = bonusAgilidad;
    }

    public int getBonusInteligencia() {
        return bonusInteligencia;
    }

    public void setBonusInteligencia(int bonusInteligencia) {
        this.bonusInteligencia = bonusInteligencia;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
