/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clases;

/**
 *
 * @author claud
 */
public class Empleado {
    protected String dni;
    protected String nombres;
    protected String apellidos;
    protected String usuario;
    protected String contrasena;

    public Empleado(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.contrasena = contrasena;
    }
    
    
}
