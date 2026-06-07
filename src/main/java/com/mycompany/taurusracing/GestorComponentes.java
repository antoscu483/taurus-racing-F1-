/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.taurusracing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author antos
 */
public class GestorComponentes {
    private final List<Componente> inventario; 
    
    public GestorComponentes() {
        this.inventario = new ArrayList<>();
        //carga inicial para que la tabla no arranque vacía 
        inventario.add(new UnidadPotencia("PU-01", "Motor Combustion", 4000.0, "ICE"));
        inventario.add(new CajaCambios("GB-01", "Caja Peincipal", 3500.0));
    }
    public void agregarComponente(Componente c) throws ComponenteDuplicadoException {
        for (Componente comp : inventario) {
            if (comp.getId().equalsIgnoreCase(c.getId())) {
                throw new ComponenteDuplicadoException("El ID " + c.getId() + "ya existe en el sistema.");
            }
        }
        inventario.add(c);
    }
    public List<Componente> obtenerTodos() {
        return inventario;
    }
    public Componente buscarPorId(String idBuscado) {
        for (Componente c : inventario) {
            if (c.getId().equalsIgnoreCase(idBuscado)) {
                return c;
            }
        }
        return null;
    }
    public void ordenarPorMayorDesgaste() {
        int n = inventario.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1; j++){
                if (inventario.get(j).getKmAcumulado() < inventario.get(j+1).getKmAcumulado()) {
                    Componente temp = inventario.get(j);
                    inventario.set(j, inventario.get(j+1));
                    inventario.set(j+1, temp);
                }
            }
        }
    }
}
