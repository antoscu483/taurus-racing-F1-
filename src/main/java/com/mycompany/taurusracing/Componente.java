package com.mycompany.taurusracing;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author antos
 */
//atributos en private respetando el encapsulamiento
abstract class Componente {
    private String id;
    private String nombre;
    private double kmAcumulado;
    private double kmLimite;
    
    public Componente(String id, String nombre, double kmLimite){
        this.id = id;
        this.nombre = nombre;
        this.kmAcumulado = 0.0;
        this.kmLimite = kmLimite;
    }
    
    //metodos abstractos, cada subclase definirá su comportamiento
    public abstract boolean enEstadoCritico();
    public abstract String obtenerTipo();
    
    //agregarKm lanza excepcion cuando km es menor o igual a 0
    public void agregarKm(double km) throws KmInvalidoException {
        if (km <= 0) {
            throw new KmInvalidoException(
            "El valor de kilometros debe ser mayor a cero. Recibido: " + km);
        }
        this.kmAcumulado += km;
    }
    
    // Calcula el porcentaje de desgaste sobre el limite
    public double calcularPorcentaje() {
        if (kmLimite <= 0) return 0;
        return (kmAcumulado / kmLimite) * 100.0;
    }

    // Getters
    public String getId()           { return id; }
    public String getNombre()       { return nombre; }
    public double getKmAcumulado()  { return kmAcumulado; }
    public double getKmLimite()     { return kmLimite; }
}
