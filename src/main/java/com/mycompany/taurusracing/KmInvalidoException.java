/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.taurusracing;

/**
 *
 * @author antos
 */
//Excepcion personalizada para kilometros invaidos
//Aplica manejo de excepciones
public class KmInvalidoException extends Exception {

    public KmInvalidoException(String mensaje) {
        super(mensaje);
    }
    
}
