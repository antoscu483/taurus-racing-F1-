/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.taurusracing;

/**
 *
 * @author antos
 */
class UnidadPotencia extends Componente {
     private String tipoPU;
      
     public UnidadPotencia(String id, String nombre, double kmLimite, String tipoPU){
     super(id, nombre, kmLimite);
     this.tipoPU = tipoPU;
    }
     
     @Override
     public boolean enEstadoCritico() {
         return calcularPorcentaje() >= 80.0;
     }
     
     @Override
     public String obtenerTipo() {
         return "Motor (" + tipoPU + ")";
     }
}

//clase caja de cambios hereda de componentes
//debe tener un minimo de 6 eventos consecutivos 
//aplica herencia y polimorfismo
class CajaCambios extends Componente {
    private int eventosConsecutivos;
    
    public CajaCambios(String id, String nombre, double kmLimite) {
       super(id, nombre, kmLimite);
       this.eventosConsecutivos = 0;
    }
    
    public void registrarEvento() {
        this.eventosConsecutivos++;
    }
    
    public void reiniciarEventos() {
        this.eventosConsecutivos = 0;
    }
    
    public int getEventosConsecutivos() {
        return eventosConsecutivos; 
    }
    
    //critico si supera 80% de km o si tiene menos de 6 eventos y supera 90% de km
    @Override
    public boolean enEstadoCritico() {
        boolean desgasteCritico = calcularPorcentaje() >= 80.0;
        boolean cicloCritico = eventosConsecutivos < 6 && calcularPorcentaje() >= 90.0;
        return desgasteCritico || cicloCritico;
    }
    
    @Override
    public String obtenerTipo() {
        return "Transmisión (CDG)";
    }

}