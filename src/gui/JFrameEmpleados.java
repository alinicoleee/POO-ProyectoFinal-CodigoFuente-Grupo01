package gui;

import gestion.GestorDeMemoria;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import modelo.*;

/** RF01 - Gestión de personal (solo Administrador). Modelo para las demás ventanas CRUD. */
public class JFrameEmpleados extends JFrame {
    private GestorDeMemoria sistema;
    private DefaultTableModel modelo;
    private String dniSeleccionado = null; // null = no hay fila seleccionada

    public JFrameEmpleados(GestorDeMemoria sistema) {
        this.sistema = sistema;
        initComponents();
        setSize(850, 560);
        setLocationRelativeTo(null);

        form.setBorder(BorderFactory.createTitledBorder("Datos del empleado"));
        cboRol.setModel(new DefaultComboBoxModel<>(new String[]{
            Administrador.ROL_ADMIN, AsesorInmobiliario.ROL_ASESOR, IngenieroResidente.ROL_INGENIERO
        }));
        cboProyecto.addItem("(ninguno)");
        Proyecto[] ps = sistema.getProyectos().getTodos();
        for (int i = 0; i < ps.length; i++) cboProyecto.addItem(ps[i].getCodigo());

        cboRol.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarCamposIngeniero();
            }
        });
        actualizarCamposIngeniero();

        // ---- tabla ----
        modelo = new DefaultTableModel(
                new String[]{"DNI", "Nombres", "Apellidos", "Usuario", "Rol", "CIP", "Proyecto"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla.setModel(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) cargarSeleccion();
            }
        });

        // ---- botones ----
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrar();
            }
        });
        btnModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificar();
            }
        });
        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiar();
            }
        });
        refrescarTabla();
    }

    private void actualizarCamposIngeniero() {
        boolean esIng = IngenieroResidente.ROL_INGENIERO.equals(cboRol.getSelectedItem());
        txtCip.setEnabled(esIng);
        cboProyecto.setEnabled(esIng);
        if (!esIng) {
            txtCip.setText("");
            cboProyecto.setSelectedIndex(0);
        }
    }

    /** Lee el formulario y crea el objeto del rol elegido. */
    private Empleado construirDesdeFormulario() {
        String dni = txtDni.getText().trim();
        String nom = txtNombres.getText().trim();
        String ape = txtApellidos.getText().trim();
        String usu = txtUsuario.getText().trim();
        String cla = new String(txtClave.getPassword());
        String rol = (String) cboRol.getSelectedItem();
        if (Administrador.ROL_ADMIN.equals(rol)) {
            return new Administrador(dni, nom, ape, usu, cla);
        } else if (AsesorInmobiliario.ROL_ASESOR.equals(rol)) {
            return new AsesorInmobiliario(dni, nom, ape, usu, cla);
        } else {
            String proy = cboProyecto.getSelectedIndex() <= 0 ? "" : (String) cboProyecto.getSelectedItem();
            return new IngenieroResidente(dni, nom, ape, usu, cla, txtCip.getText().trim(), proy);
        }
    }

    private void registrar() {
        String err = sistema.getEmpleados().registrar(construirDesdeFormulario());
        if (err != null) { error(err); return; }
        info("Empleado registrado correctamente.");
        limpiar();
        refrescarTabla();
    }

    private void modificar() {
        if (dniSeleccionado == null) { error("Seleccione un empleado de la tabla."); return; }
        String err = sistema.getEmpleados().modificar(dniSeleccionado, construirDesdeFormulario());
        if (err != null) { error(err); return; }
        info("Empleado modificado correctamente.");
        limpiar();
        refrescarTabla();
    }

    private void eliminar() {
        if (dniSeleccionado == null) { error("Seleccione un empleado de la tabla."); return; }
        if (dniSeleccionado.equals(sistema.getUsuarioActual().getDni())) {
            error("No puede eliminar al usuario con el que inició sesión.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar al empleado seleccionado?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        String err = sistema.getEmpleados().eliminar(dniSeleccionado);
        if (err != null) { error(err); return; }
        info("Empleado eliminado.");
        limpiar();
        refrescarTabla();
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        Empleado e = sistema.getEmpleados().buscarPorDni((String) modelo.getValueAt(fila, 0));
        if (e == null) return;
        dniSeleccionado = e.getDni();
        txtDni.setText(e.getDni());
        txtNombres.setText(e.getNombres());
        txtApellidos.setText(e.getApellidos());
        txtUsuario.setText(e.getUsuario());
        txtClave.setText(e.getClave());
        cboRol.setSelectedItem(e.getRol());
        if (e instanceof IngenieroResidente) {
            IngenieroResidente ing = (IngenieroResidente) e;
            txtCip.setText(ing.getCip());
            cboProyecto.setSelectedItem(ing.getCodigoProyecto());
        }
    }

    private void limpiar() {
        dniSeleccionado = null;
        txtDni.setText(""); txtNombres.setText(""); txtApellidos.setText("");
        txtUsuario.setText(""); txtClave.setText(""); txtCip.setText("");
        cboRol.setSelectedIndex(0);
        cboProyecto.setSelectedIndex(0);
        tabla.clearSelection();
    }

    /** Los cambios se reflejan de inmediato en la tabla. */
    private void refrescarTabla() {
        modelo.setRowCount(0);
        Empleado[] todos = sistema.getEmpleados().getTodos();
        for (int i = 0; i < todos.length; i++) {
            Empleado e = todos[i];
            String cip = "";
            String proy = "";
            if (e instanceof IngenieroResidente) {
                cip = ((IngenieroResidente) e).getCip();
                proy = ((IngenieroResidente) e).getCodigoProyecto();
            }
            modelo.addRow(new Object[]{e.getDni(), e.getNombres(), e.getApellidos(), e.getUsuario(), e.getRol(), cip, proy});
        }
    }

    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }
    private void info(String m) { JOptionPane.showMessageDialog(this, m, "Información", JOptionPane.INFORMATION_MESSAGE); }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        form = new javax.swing.JPanel();
        lblDni = new javax.swing.JLabel();
        txtDni = new javax.swing.JTextField();
        lblNombres = new javax.swing.JLabel();
        txtNombres = new javax.swing.JTextField();
        lblApellidos = new javax.swing.JLabel();
        txtApellidos = new javax.swing.JTextField();
        lblUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        lblClave = new javax.swing.JLabel();
        txtClave = new javax.swing.JPasswordField();
        lblRol = new javax.swing.JLabel();
        cboRol = new javax.swing.JComboBox();
        lblCip = new javax.swing.JLabel();
        txtCip = new javax.swing.JTextField();
        lblProyecto = new javax.swing.JLabel();
        cboProyecto = new javax.swing.JComboBox();
        scrollEmpleados = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        botones = new javax.swing.JPanel();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gestión de Personal");

        form.setLayout(new java.awt.GridLayout(0, 4, 8, 8));

        lblDni.setText("DNI:");
        form.add(lblDni);
        form.add(txtDni);

        lblNombres.setText("Nombres:");
        form.add(lblNombres);
        form.add(txtNombres);

        lblApellidos.setText("Apellidos:");
        form.add(lblApellidos);
        form.add(txtApellidos);

        lblUsuario.setText("Usuario:");
        form.add(lblUsuario);
        form.add(txtUsuario);

        lblClave.setText("Contraseña:");
        form.add(lblClave);
        form.add(txtClave);

        lblRol.setText("Rol:");
        form.add(lblRol);
        form.add(cboRol);

        lblCip.setText("CIP (ingeniero):");
        form.add(lblCip);
        form.add(txtCip);

        lblProyecto.setText("Proyecto (ingeniero):");
        form.add(lblProyecto);
        form.add(cboProyecto);

        getContentPane().add(form, java.awt.BorderLayout.NORTH);

        scrollEmpleados.setViewportView(tabla);

        getContentPane().add(scrollEmpleados, java.awt.BorderLayout.CENTER);

        btnRegistrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/informacion.png"))); // NOI18N
        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });
        botones.add(btnRegistrar);

        btnModificar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/modificar.png"))); // NOI18N
        btnModificar.setText("Modificar");
        botones.add(btnModificar);

        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/eliminar.png"))); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnEliminar.setInheritsPopupMenu(true);
        btnEliminar.setMaximumSize(new java.awt.Dimension(20, 20));
        btnEliminar.setMinimumSize(new java.awt.Dimension(19, 19));
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        botones.add(btnEliminar);

        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/limpiar.png"))); // NOI18N
        btnLimpiar.setText("Limpiar");
        botones.add(btnLimpiar);

        getContentPane().add(botones, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRegistrarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel botones;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox cboProyecto;
    private javax.swing.JComboBox cboRol;
    private javax.swing.JPanel form;
    private javax.swing.JLabel lblApellidos;
    private javax.swing.JLabel lblCip;
    private javax.swing.JLabel lblClave;
    private javax.swing.JLabel lblDni;
    private javax.swing.JLabel lblNombres;
    private javax.swing.JLabel lblProyecto;
    private javax.swing.JLabel lblRol;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JScrollPane scrollEmpleados;
    private javax.swing.JTable tabla;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtCip;
    private javax.swing.JPasswordField txtClave;
    private javax.swing.JTextField txtDni;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
