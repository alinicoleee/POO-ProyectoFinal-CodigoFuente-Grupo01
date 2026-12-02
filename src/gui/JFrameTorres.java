package gui;

import gestion.GestorDeMemoria;

public final class JFrameTorres extends javax.swing.JFrame {
    public JFrameTorres(GestorDeMemoria sistema) {
        initComponents();
        new Registros(this, sistema, "VISTA_TORRES", pestanas);
        setSize(1000, 520);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pestanas = new javax.swing.JTabbedPane();
        panel1 = new javax.swing.JPanel();
        scroll1 = new javax.swing.JScrollPane();
        tabla1 = new javax.swing.JTable();
        acciones1 = new javax.swing.JPanel();
        panel1.setLayout(new java.awt.BorderLayout());
        scroll1.setViewportView(tabla1);
        panel1.add(scroll1, java.awt.BorderLayout.CENTER);
        panel1.add(acciones1, java.awt.BorderLayout.SOUTH);
        pestanas.addTab("Unidades por torre y piso", panel1);

        panel2 = new javax.swing.JPanel();
        scroll2 = new javax.swing.JScrollPane();
        tabla2 = new javax.swing.JTable();
        acciones2 = new javax.swing.JPanel();
        panel2.setLayout(new java.awt.BorderLayout());
        scroll2.setViewportView(tabla2);
        panel2.add(scroll2, java.awt.BorderLayout.CENTER);
        panel2.add(acciones2, java.awt.BorderLayout.SOUTH);
        pestanas.addTab("Inventario por torre", panel2);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Vista de torres");
        getContentPane().add(pestanas, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane pestanas;
    private javax.swing.JPanel panel1;
    private javax.swing.JScrollPane scroll1;
    private javax.swing.JTable tabla1;
    private javax.swing.JPanel acciones1;
    private javax.swing.JPanel panel2;
    private javax.swing.JScrollPane scroll2;
    private javax.swing.JTable tabla2;
    private javax.swing.JPanel acciones2;
    // End of variables declaration//GEN-END:variables
}
