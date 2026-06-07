package com.mycompany.taurusracing;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author antos
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// ============================================================
//  TaurusRacingUI — Vista (interfaz grafica Swing)
//  CORRECCIONES respecto al original:
//   1. Tabla agrega columna "Desgaste %" — dato clave que faltaba
//   2. Filas criticas se colorean en rojo automaticamente
//   3. Boton "Agregar Km" — funcionalidad nueva para demostrar
//      el manejo de KmInvalidoException en la vista
//   4. Manejo de ComponenteDuplicadoException al agregar
//   5. main() movido a clase Main separada (MVC correcto)
// ============================================================
public class TaurusRacingUI extends JFrame {

    private GestorComponentes gestor;
    private JTable            tablaComponentes;
    private DefaultTableModel modeloTabla;

    public TaurusRacingUI() {
        gestor = new GestorComponentes();
        inicializarVentana();
    }

    private void inicializarVentana() {
        setTitle("Taurus Racing F1 - Gestion de Componentes");
        setSize(780, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── PANEL SUPERIOR — botones ──────────────────────────
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton btnAgregar   = new JButton("Agregar Pieza");
        JButton btnAgregarKm = new JButton("Agregar Km");
        JButton btnOrdenar   = new JButton("Ordenar por Desgaste");
        JButton btnBuscar    = new JButton("Buscar por ID");

        panelBotones.add(btnAgregar);
        panelBotones.add(btnAgregarKm);
        panelBotones.add(btnOrdenar);
        panelBotones.add(btnBuscar);
        add(panelBotones, BorderLayout.NORTH);

        // ── PANEL CENTRAL — tabla ─────────────────────────────
        // CORRECCIÓN: se agrego la columna "Desgaste %" que faltaba
        String[] columnas = {"ID", "Nombre", "Tipo", "Km Actual", "Km Limite", "Desgaste %", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabla de solo lectura
            }
        };
        tablaComponentes = new JTable(modeloTabla);
        tablaComponentes.setRowHeight(24);

        // CORRECCIÓN: colorear filas criticas en rojo
        tablaComponentes.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                String estado = (String) table.getValueAt(row, 6);
                if ("CRITICO".equals(estado)) {
                    c.setBackground(isSelected ? new Color(180, 60, 60) : new Color(255, 200, 200));
                } else {
                    c.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                }
                return c;
            }
        });

        add(new JScrollPane(tablaComponentes), BorderLayout.CENTER);

        // ── PANEL INFERIOR — barra de estado ─────────────────
        JLabel lblEstado = new JLabel("  Sistema listo.");
        lblEstado.setBorder(BorderFactory.createEtchedBorder());
        add(lblEstado, BorderLayout.SOUTH);

        actualizarTabla();

        // ── EVENTOS ───────────────────────────────────────────

        // Agregar nueva pieza
        btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String id     = JOptionPane.showInputDialog(null, "Ingrese ID:");
                    String nombre = JOptionPane.showInputDialog(null, "Ingrese Nombre:");
                    String kmStr  = JOptionPane.showInputDialog(null, "Ingrese Km Limite:");

                    if (id == null || nombre == null || kmStr == null) return;
                    if (id.trim().isEmpty() || nombre.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(null,
                            "El ID y el nombre no pueden estar vacios.",
                            "Dato invalido", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    //NumberFormatException capturada por valor invalido
                    double kmLimite = Double.parseDouble(kmStr.trim());
                    if (kmLimite <= 0) {
                        JOptionPane.showMessageDialog(null,
                            "El Km Limite debe ser mayor a cero.",
                            "Dato invalido", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    Componente nuevo = new UnidadPotencia(id.trim(), nombre.trim(), kmLimite, "ICE");

                    // CORRECCIÓN: captura ComponenteDuplicadoException (nueva excepcion)
                    gestor.agregarComponente(nuevo);
                    actualizarTabla();
                    lblEstado.setText("  Componente agregado: " + nombre.trim());
                    JOptionPane.showMessageDialog(null, "Componente agregado con exito.");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null,
                        "Error: el Km Limite debe ser un numero valido.",
                        "Error de formato", JOptionPane.ERROR_MESSAGE);
                } catch (ComponenteDuplicadoException ex){
                    JOptionPane.showMessageDialog(null, 
                            ex.getMessage(),
                            "Componente Duplicado", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Agregar km a una pieza existente — demuestra KmInvalidoException
        btnAgregarKm.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String idBusqueda = JOptionPane.showInputDialog(null, "ID del componente:");
                if (idBusqueda == null) return;

                Componente c = gestor.buscarPorId(idBusqueda.trim());
                if (c == null) {
                    JOptionPane.showMessageDialog(null,
                        "No se encontro el ID: " + idBusqueda,
                        "No encontrado", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String kmStr = JOptionPane.showInputDialog(null,
                        "Km a agregar a " + c.getNombre() + ":");
                if (kmStr == null) return;

                try {
                    double km = Double.parseDouble(kmStr.trim());
                    // CORRECCIÓN: captura KmInvalidoException (antes se ignoraba silenciosamente)
                    c.agregarKm(km);
                    actualizarTabla();
                    lblEstado.setText("  Km actualizados para: " + c.getNombre());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null,
                        "Error: ingrese un numero valido.",
                        "Error de formato", JOptionPane.ERROR_MESSAGE);
                } catch (KmInvalidoException ex) {
                    JOptionPane.showMessageDialog(null,
                        "Error: " + ex.getMessage(),
                        "Km invalido", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Ordenar por desgaste
        btnOrdenar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gestor.ordenarPorMayorDesgaste();
                actualizarTabla();
                lblEstado.setText("  Inventario ordenado por desgaste (mayor a menor).");
            }
        });

        // Buscar por ID
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String idBusqueda = JOptionPane.showInputDialog(null, "Ingrese ID a buscar:");
                if (idBusqueda == null) return;

                Componente encontrado = gestor.buscarPorId(idBusqueda.trim());
                if (encontrado != null) {
                    String estado = encontrado.enEstadoCritico() ? "CRITICO" : "OK";
                    JOptionPane.showMessageDialog(null,
                        "Pieza encontrada:\n"
                        + "  ID:       " + encontrado.getId()       + "\n"
                        + "  Nombre:   " + encontrado.getNombre()   + "\n"
                        + "  Tipo:     " + encontrado.obtenerTipo() + "\n"
                        + "  Desgaste: " + String.format("%.1f", encontrado.calcularPorcentaje()) + "%\n"
                        + "  Estado:   " + estado,
                        "Resultado de busqueda", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(null,
                        "No se encontro ningun componente con ID: " + idBusqueda,
                        "No encontrado", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    // Refresca la tabla con el estado actual del inventario
    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        for (Componente c : gestor.obtenerTodos()) {
            String estado = c.enEstadoCritico() ? "CRITICO" : "OK";
            Object[] fila = {
                c.getId(),
                c.getNombre(),
                c.obtenerTipo(),
                String.format("%.1f", c.getKmAcumulado()),
                String.format("%.1f", c.getKmLimite()),
                String.format("%.1f%%", c.calcularPorcentaje()),  // columna nueva
                estado
            };
            modeloTabla.addRow(fila);
        }
    }
}