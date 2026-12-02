package gestion;

import java.time.LocalDate;
import modelo.Empleado;

/**
 * Objeto central: contiene todos los gestion (la "memoria" del sistema).
 * Se crea UNA vez en Main y se pasa a cada ventana por el constructor.
 */
public class GestorDeMemoria {
    private administrador_empleados empleados = new administrador_empleados();
    private administrador_proyectos proyectos = new administrador_proyectos();
    private administrador_clientes clientes = new administrador_clientes();
    private administrador_adicionales adicionales = new administrador_adicionales();
    private administrador_ventas ventas = new administrador_ventas();

    private Empleado usuarioActual;
    private int diasSimulados = 0; // para probar vencimientos sin esperar días reales

    /** Fecha "de hoy" del sistema (real + días simulados para demostraciones). */
    public LocalDate hoy() {
        return LocalDate.now().plusDays(diasSimulados);
    }

    public String avanzarDias(int dias) {
        if (dias < 1) return "Los días deben ser mayor o igual a 1.";
        diasSimulados = diasSimulados + dias;
        ventas.actualizarEstados(hoy());
        return null;
    }
    

    public administrador_empleados getEmpleados() { return empleados; }
    public administrador_proyectos getProyectos() { return proyectos; }
    public administrador_clientes getClientes() { return clientes; }
    public administrador_adicionales getAdicionales() { return adicionales; }
    public administrador_ventas getVentas() { return ventas; }
    public Empleado getUsuarioActual() { return usuarioActual; }
    public void setUsuarioActual(Empleado e) { this.usuarioActual = e; }
    public int getDiasSimulados() { return diasSimulados; }
}
