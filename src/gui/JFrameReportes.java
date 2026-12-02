package gui;

import gestion.GestorDeMemoria;

public final class JFrameReportes extends javax.swing.JFrame {
    public JFrameReportes(GestorDeMemoria sistema) {
        initComponents();
        new Registros(this, sistema, "REPORTES", pestanas);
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
        panel2 = new javax.swing.JPanel();
        scroll2 = new javax.swing.JScrollPane();
        tabla2 = new javax.swing.JTable();
        acciones2 = new javax.swing.JPanel();
        panel3 = new javax.swing.JPanel();
        scroll3 = new javax.swing.JScrollPane();
        tabla3 = new javax.swing.JTable();
        acciones3 = new javax.swing.JPanel();
        panel4 = new javax.swing.JPanel();
        scroll4 = new javax.swing.JScrollPane();
        tabla4 = new javax.swing.JTable();
        acciones4 = new javax.swing.JPanel();
        panel5 = new javax.swing.JPanel();
        scroll5 = new javax.swing.JScrollPane();
        tabla5 = new javax.swing.JTable();
        acciones5 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Reportes gerenciales");

        panel1.setLayout(new java.awt.BorderLayout());

        scroll1.setViewportView(tabla1);

        panel1.add(scroll1, java.awt.BorderLayout.CENTER);
        panel1.add(acciones1, java.awt.BorderLayout.SOUTH);

        pestanas.addTab("Unidades por torre y piso", panel1);

        panel2.setLayout(new java.awt.BorderLayout());

        scroll2.setViewportView(tabla2);

        panel2.add(scroll2, java.awt.BorderLayout.CENTER);
        panel2.add(acciones2, java.awt.BorderLayout.SOUTH);

        pestanas.addTab("Inventario por torre", panel2);

        panel3.setLayout(new java.awt.BorderLayout());

        scroll3.setViewportView(tabla3);

        panel3.add(scroll3, java.awt.BorderLayout.CENTER);
        panel3.add(acciones3, java.awt.BorderLayout.SOUTH);

        pestanas.addTab("Productividad", panel3);

        panel4.setLayout(new java.awt.BorderLayout());

        scroll4.setViewportView(tabla4);

        panel4.add(scroll4, java.awt.BorderLayout.CENTER);
        panel4.add(acciones4, java.awt.BorderLayout.SOUTH);

        pestanas.addTab("Cartera morosa", panel4);

        panel5.setLayout(new java.awt.BorderLayout());

        scroll5.setViewportView(tabla5);

        panel5.add(scroll5, java.awt.BorderLayout.CENTER);
        panel5.add(acciones5, java.awt.BorderLayout.SOUTH);

        pestanas.addTab("Ingresos", panel5);

        getContentPane().add(pestanas, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel acciones1;
    private javax.swing.JPanel acciones2;
    private javax.swing.JPanel acciones3;
    private javax.swing.JPanel acciones4;
    private javax.swing.JPanel acciones5;
    private javax.swing.JPanel panel1;
    private javax.swing.JPanel panel2;
    private javax.swing.JPanel panel3;
    private javax.swing.JPanel panel4;
    private javax.swing.JPanel panel5;
    private javax.swing.JTabbedPane pestanas;
    private javax.swing.JScrollPane scroll1;
    private javax.swing.JScrollPane scroll2;
    private javax.swing.JScrollPane scroll3;
    private javax.swing.JScrollPane scroll4;
    private javax.swing.JScrollPane scroll5;
    private javax.swing.JTable tabla1;
    private javax.swing.JTable tabla2;
    private javax.swing.JTable tabla3;
    private javax.swing.JTable tabla4;
    private javax.swing.JTable tabla5;
    // End of variables declaration//GEN-END:variables
}
