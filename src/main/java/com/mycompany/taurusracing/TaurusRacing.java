package com.mycompany.taurusracing;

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
                new TaurusRacingUI().setVisible(true);
            }
        });
    }
}
