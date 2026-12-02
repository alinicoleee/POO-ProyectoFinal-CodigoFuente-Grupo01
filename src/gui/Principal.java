package gui;

import fondo.PanelTransparente;
import fondo.fondoinmobiliario;
import gestion.GestorDeMemoria;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;
import modelo.Empleado;
import modelo.Administrador;

/**
 * Menú principal: cada usuario ve SOLO las opciones que su rol permite (RF09),
 * preguntando a empleado.puedeAcceder(modulo) -> polimorfismo.
 */
public class Principal extends JFrame {
    private GestorDeMemoria sistema;
    private Empleado usuario;
    private JFrame[] ventanas = new JFrame[4];
    private int cantidadVentanas;
    private fondoinmobiliario fondo;

    public Principal(GestorDeMemoria sistema) {
        this.sistema = sistema;
        this.usuario = sistema.getUsuarioActual();
        initComponents();
        
        fondo = new fondoinmobiliario();
        fondo.setLayout(new java.awt.BorderLayout());
        this.setContentPane(fondo);
        
        PanelTransparente tarjeta = new PanelTransparente();
        tarjeta.setLayout(new java.awt.BorderLayout());
        tarjeta.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 25, 15, 25));

        tarjeta.add(lblInfo, java.awt.BorderLayout.CENTER);

        javax.swing.JPanel contenedor = new javax.swing.JPanel(new java.awt.GridBagLayout());
        contenedor.setOpaque(false);
        contenedor.add(tarjeta);

        fondo.add(contenedor, java.awt.BorderLayout.CENTER);
        
        lblInfo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblInfo.setVerticalAlignment(javax.swing.SwingConstants.CENTER);
        lblInfo.setForeground(java.awt.Color.WHITE);

        setSize(720, 420);
        setLocationRelativeTo(null);

        JMenuBar barra = new JMenuBar();
        agregarOpcion(barra, "Personal", "PERSONAL");
        agregarOpcion(barra, "Proyectos y Unidades", "PROYECTOS");
        agregarOpcion(barra, "Adicionales y Paquetes", "ADICIONALES");
        agregarOpcion(barra, "Clientes", "CLIENTES");
        agregarOpcion(barra, "Ventas", "VENTAS");
        agregarOpcion(barra, "Pagos", "PAGOS");
        agregarOpcion(barra, "Estado de Cuenta", "ESTADO_CUENTA");
        agregarOpcion(barra, "Avance de Obra", "AVANCE");
        agregarOpcion(barra, "Entrega y Postventa", "ENTREGA");
        agregarOpcion(barra, "Vista Torres", "VISTA_TORRES");
        agregarOpcion(barra, "Reportes", "REPORTES");

        JMenu sesion = new JMenu("Sesión");
        if (Administrador.ROL_ADMIN.equals(usuario.getRol())) {
            JMenuItem avanzar = new JMenuItem("Avanzar fecha del sistema (demo)");
            avanzar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    avanzarFecha();
                }
            });
            sesion.add(avanzar);
        }
        JMenuItem cerrar = new JMenuItem("Cerrar sesión");
        cerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        });
        sesion.add(cerrar);
        barra.add(sesion);
        setJMenuBar(barra);

        actualizarInfo();
    }

    private void actualizarInfo() {
        lblInfo.setText("<html><div style='text-align:center'><h2>Bienvenido, " + usuario.getNombreCompleto()
                + "</h2>Rol: <b>" + usuario.getRol() + "</b><br>Fecha del sistema: <b>" + sistema.hoy()
                + "</b></div></html>");

        lblInfo.setForeground(java.awt.Color.WHITE);
        lblInfo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblInfo.setVerticalAlignment(javax.swing.SwingConstants.CENTER);
    }

    private void agregarOpcion(JMenuBar barra, String texto, String modulo) {
        if (!usuario.puedeAcceder(modulo)) return; // si no tiene permiso, la opción ni aparece
        JMenu menu = new JMenu(texto);
        JMenuItem item = new JMenuItem("Abrir " + texto);
        item.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrir(modulo);
            }
        });
        menu.add(item);
        barra.add(menu);
    }

    private void abrir(String modulo) {
        if (!usuario.puedeAcceder(modulo) || sistema.getUsuarioActual() != usuario) return;
        JFrame ventana;
        switch (modulo) {
            case "PERSONAL":
                ventana = new JFrameEmpleados(sistema);
                break;
            case "PROYECTOS":
                ventana = new JFrameProyectos(sistema);
                break;
            case "ADICIONALES":
                ventana = new JFrameAdicionales(sistema);
                break;
            case "CLIENTES":
                ventana = new JFrameClientes(sistema);
                break;
            case "VENTAS":
                ventana = new JFrameVentas(sistema);
                break;
            case "PAGOS":
                ventana = new JFramePagos(sistema);
                break;
            case "ESTADO_CUENTA":
                ventana = new JFrameEstadoCuenta(sistema);
                break;
            case "AVANCE":
                ventana = new JFrameAvanceObra(sistema);
                break;
            case "ENTREGA":
                ventana = new JFrameEntrega(sistema);
                break;
            case "VISTA_TORRES":
                ventana = new JFrameTorres(sistema);
                break;
            case "REPORTES":
                ventana = new JFrameReportes(sistema);
                break;
            default: throw new IllegalArgumentException("Módulo desconocido.");
        }
        int activas = 0;
        for (int i = 0; i < cantidadVentanas; i++) {
            if (ventanas[i].isDisplayable()) {
                ventanas[activas++] = ventanas[i];
            }
        }
        for (int i = activas; i < cantidadVentanas; i++) ventanas[i] = null;
        cantidadVentanas = activas;
        if (cantidadVentanas == ventanas.length) {
            JFrame[] nuevasVentanas = new JFrame[ventanas.length * 2];
            for (int i = 0; i < cantidadVentanas; i++) nuevasVentanas[i] = ventanas[i];
            ventanas = nuevasVentanas;
        }
        ventanas[cantidadVentanas++] = ventana;
        ventana.setVisible(true);
    }

    private void avanzarFecha() {
    String s = JOptionPane.showInputDialog(this, "¿Cuántos días desea avanzar la fecha del sistema?", "30");
    if (s == null) return;
    try {
        int dias = Integer.parseInt(s.trim());
        String err = sistema.avanzarDias(dias);
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        actualizarInfo();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Ingrese un número entero válido.", "Error", JOptionPane.ERROR_MESSAGE);
    }
    }

    private void cerrarSesion() {
        for (int i = 0; i < cantidadVentanas; i++) {
            ventanas[i].dispose();
            ventanas[i] = null;
        }
        cantidadVentanas = 0;
        sistema.setUsuarioActual(null);
        new JLoggin(sistema).setVisible(true);
        dispose();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblInfo = new javax.swing.JLabel();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Constructora - Menú principal");

        lblInfo.setText("Gestión de condominios");
        lblInfo.setHorizontalAlignment(0);
        getContentPane().add(lblInfo, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblInfo;
    // End of variables declaration//GEN-END:variables
}
