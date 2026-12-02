package gui;

import gestion.GestorDeMemoria;

public final class JFrameEstadoCuenta extends javax.swing.JFrame {
    public JFrameEstadoCuenta(GestorDeMemoria sistema) {
        initComponents();
        new Registros(this, sistema, "ESTADO_CUENTA", pestanas);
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
        pestanas.addTab("Contratos", panel1);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Estado de cuenta");
        getContentPane().add(pestanas, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane pestanas;
    private javax.swing.JPanel panel1;
    private javax.swing.JScrollPane scroll1;
    private javax.swing.JTable tabla1;
    private javax.swing.JPanel acciones1;
    // End of variables declaration//GEN-END:variables
}
