/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.taurusracing;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author antos
 */
public class GestorComponentes {
 //manejo de excepciones SQLException 
    public void agregarComponente(Componente c) throws SQLException{
        String sql = "INSERT INTO componentes (nombre, tipo, km_limite, km_acumulado, estado, temporada) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
                PreparedStatement pstmt = con.prepareStatement(sql)) {
            
            pstmt.setString(1, c.getNombre());
            pstmt.setString(2, c.obtenerTipo());
            pstmt.setDouble(3, c.getKmLimite());
            pstmt.setDouble(4, c.getKmAcumulado());
            pstmt.setString(5, c.enEstadoCritico() ? "CRITICO" : "Nuevo");
            pstmt.setInt(6, 2026); // Temporada actual
            
            pstmt.executeUpdate();
        }
    }
    public List<Componente> obtenerTodos() throws SQLException {
        List<Componente> inventario = new ArrayList<>();
        String sql = "SELECT * FROM componentes";
        try (Connection con = ConexionBD.getConexion();
                PreparedStatement pstmt = con.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String idStr = String.valueOf(rs.getInt("componente_id"));
                String nombre = rs.getString("nombre");
                String tipo = rs.getString("tipo");
                double kmLimite = rs.getDouble("km_limite");
                double kmAcum = rs.getDouble("km_acumulado");
                
                Componente comp;
                // Polimorfismo basado en los datos de MySQL
                if (tipo.contains("Transmisión") || tipo.contains("Caja")) {
                    comp = new CajaCambios(idStr, nombre, kmLimite);
                } else {
                    comp = new UnidadPotencia(idStr, nombre, kmLimite, tipo);
                }
                
                // Forzamos el kilometraje guardado en la BD
                try {
                    comp.agregarKm(kmAcum); 
                } catch (KmInvalidoException ignored) {}
                
                inventario.add(comp);
            }
        }
        return inventario;
    }
    //busqueda secuencial
    public Componente buscarPorId(String idStr) throws SQLException {
        List<Componente> inventario = obtenerTodos();
        for (Componente c : inventario) {
            if (c.getId().equals(idStr)) {
                return c;
            }
        }
        return null; // Si no lo encuentra
    }
    
    public List<Componente> obtenerTodosOrdenados() throws SQLException {
        List<Componente> inventario = obtenerTodos();
        int n = inventario.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                // Ordena de mayor desgaste a menor desgaste
                if (inventario.get(j).calcularPorcentaje() < inventario.get(j + 1).calcularPorcentaje()) {
                    Componente temp = inventario.get(j);
                    inventario.set(j, inventario.get(j + 1));
                    inventario.set(j + 1, temp);
                }
            }
        }
        return inventario;
    }
    
    //actualizar la base de datos despues de sumar kilometros
    public void actualizarKmEnBD(Componente c) throws SQLException {
        String sql = "UPDATE componentes SET km_acumulado = ?, estado = ? WHERE componente_id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            
            pstmt.setDouble(1, c.getKmAcumulado());
            pstmt.setString(2, c.enEstadoCritico() ? "CRITICO" : "Usado");
            pstmt.setInt(3, Integer.parseInt(c.getId()));
            
            pstmt.executeUpdate();
        }
    }
}
