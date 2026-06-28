/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.taurusracing;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author antos
 */
public class ConexionBD {
    private static Connection conexion;
    
    private static final String URL = "jdbc:mysql://localhost:3306/taurus_racing?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "siglo21";
    
    //Cosntrucctor privado 
    private ConexionBD() {}
    
    public static Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            try {
                //carga el driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
                
            } catch (ClassNotFoundException ex) {
                throw new SQLException("No se encontró el driver MySql", ex);
            }
        }
    return conexion;
    }
}
