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
import java.sql.SQLException;
import java.util.List;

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
    private JTable tablaComponentes;
    private DefaultTableModel modeloTabla;
    private JLabel lblEstado;

    public TaurusRacingUI() throws SQLException {
        gestor = new GestorComponentes();
        inicializarVentana();
    }

    private void inicializarVentana() throws SQLException {
        setTitle("Taurus Racing F1 - Gestion de Componentes");
        setSize(780, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        //PANEL SUPERIOR -botones ─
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

        //PANEL CENTRAL -tabla ─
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

        //colorear filas criticas en rojo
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

        //PANEL INFERIOR - barra de estado ─
        JLabel lblEstado = new JLabel("  Sistema listo.");
        lblEstado.setBorder(BorderFactory.createEtchedBorder());
        add(lblEstado, BorderLayout.SOUTH);

        actualizarTabla();

        //EVENTOS

        // Agregar nueva pieza
        btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    // USO DE ARREGLO ESTÁTICO (Requisito de rúbrica)
                    String[] opcionesTipo = {"Motor ICE", "Motor TC", "MGU-K", "Caja de Cambios"};
                    
                    // Menú desplegable alimentado por el arreglo
                    JComboBox<String> cmbTipos = new JComboBox<>(opcionesTipo);
                    JTextField txtNombre = new JTextField();
                    JTextField txtKm = new JTextField();
                    
                    Object[] mensaje = {
                        "Nombre de la pieza:", txtNombre,
                        "Tipo de Componente:", cmbTipos,
                        "Km Límite Técnico:", txtKm
                    };
                    
                    int opcion = JOptionPane.showConfirmDialog(null, mensaje, 
                            "Registrar Nuevo Componente", JOptionPane.OK_CANCEL_OPTION);
                            
                    if (opcion == JOptionPane.OK_OPTION) {
                        String nombre = txtNombre.getText().trim();
                        String kmStr = txtKm.getText().trim();
                        String tipoElegido = (String) cmbTipos.getSelectedItem();
                        
                        if (nombre.isEmpty() || kmStr.isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Debe completar todos los campos.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        
                        double kmLimite = Double.parseDouble(kmStr);
                        
                        // Generamos el ID como "0" porque MySQL usará AUTO_INCREMENT
                        Componente nuevo;
                        if (tipoElegido.equals("Caja de Cambios")) {
                            nuevo = new CajaCambios("0", nombre, kmLimite);
                        } else {
                            nuevo = new UnidadPotencia("0", nombre, kmLimite, tipoElegido);
                        }
                        
                        // Guardamos directamente en MySQL
                        gestor.agregarComponente(nuevo);
                        actualizarTabla();
                        JOptionPane.showMessageDialog(null, "¡Pieza registrada y guardada en MySQL!");
                    }
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "El Km Límite debe ser numérico.", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (SQLException ex) {
                    // Captura correcta de la excepción de MySQL
                    JOptionPane.showMessageDialog(null, "Error en Base de Datos: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Agregar km a una pieza existente — demuestra KmInvalidoException
        btnAgregarKm.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String idBusqueda = JOptionPane.showInputDialog(null, "ID del componente (Ej: 1, 2, 3...):");
                if (idBusqueda == null || idBusqueda.trim().isEmpty()) return;

                try {
                    Componente c = gestor.buscarPorId(idBusqueda.trim());
                    if (c == null) {
                        JOptionPane.showMessageDialog(null, "No se encontró el ID: " + idBusqueda, "No encontrado", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    String kmStr = JOptionPane.showInputDialog(null, "Km a agregar al auto de Leclerc (" + c.getNombre() + "):");
                    if (kmStr == null) return;

                    double km = Double.parseDouble(kmStr.trim());
                    c.agregarKm(km);
                    
                    // ¡Acá está la clave! Guardamos el cambio en MySQL
                    gestor.actualizarKmEnBD(c);
                    
                    actualizarTabla();
                    lblEstado.setText("  Km actualizados en base de datos para: " + c.getNombre());
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Error: ingrese un número válido.", "Error de formato", JOptionPane.ERROR_MESSAGE);
                } catch (KmInvalidoException ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(), "Km inválido", JOptionPane.ERROR_MESSAGE);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error SQL: " + ex.getMessage(), "Error en BD", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // Ordenar por desgaste usando el método de Burbuja
        btnOrdenar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    List<Componente> listaOrdenada = gestor.obtenerTodosOrdenados();
                    actualizarTablaConLista(listaOrdenada);
                    lblEstado.setText("  Inventario ordenado por desgaste crítico (mayor a menor).");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error SQL: " + ex.getMessage());
                }
            }
        });
        
        // Buscar por ID secuencialmente
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String idBusqueda = JOptionPane.showInputDialog(null, "Ingrese ID a buscar (Ej: 1):");
                if (idBusqueda == null || idBusqueda.trim().isEmpty()) return;

                try {
                    Componente encontrado = gestor.buscarPorId(idBusqueda.trim());
                    if (encontrado != null) {
                        String estado = encontrado.enEstadoCritico() ? "CRITICO" : "OK";
                        JOptionPane.showMessageDialog(null,
                            "Pieza encontrada en BD:\n"
                            + "  ID:       " + encontrado.getId()       + "\n"
                            + "  Nombre:   " + encontrado.getNombre()   + "\n"
                            + "  Tipo:     " + encontrado.obtenerTipo() + "\n"
                            + "  Desgaste: " + String.format("%.1f", encontrado.calcularPorcentaje()) + "%\n"
                            + "  Estado:   " + estado,
                            "Resultado de búsqueda", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(null, "No se encontró ningún componente con ID: " + idBusqueda, "No encontrado", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error SQL: " + ex.getMessage());
                }
            }
        });
    }  

    // Refresca la tabla con el estado actual del inventario
    private void actualizarTabla() throws SQLException {
        actualizarTablaConLista(gestor.obtenerTodos());
    }
    private void actualizarTablaConLista(List<Componente> lista) {
    
        modeloTabla.setRowCount(0);
        for (Componente c : lista) {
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
