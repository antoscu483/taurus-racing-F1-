package com.mycompany.taurusracing;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */



/**
 *
 * @author antos
 */
public class TaurusRacing {

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable(){
            @Override
            public void run() {
                try {
                    new TaurusRacingUI().setVisible(true);
                } catch (SQLException ex) {
                    Logger.getLogger(TaurusRacing.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
    }
}
