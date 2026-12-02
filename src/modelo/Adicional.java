package modelo;

public class Adicional implements Validable {
    private String codigo;
    private String nombre;
    private double precio;
    private String codigoProyecto;
    private int cantidadDisponible;

    public Adicional(String codigo, String nombre, double precio, String codigoProyecto, int cantidadDisponible) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.codigoProyecto = codigoProyecto;
        this.cantidadDisponible = cantidadDisponible;
    }

    @Override
    public String validar() {
        if (Texto.vacio(codigo)) return "El código del adicional es obligatorio.";
        if (Texto.vacio(nombre)) return "El nombre del adicional es obligatorio.";
        if (precio <= 0) return "El precio debe ser mayor que 0.";
        if (Texto.vacio(codigoProyecto)) return "Debe indicar el proyecto del adicional.";
        if (cantidadDisponible < 0) return "La cantidad disponible no puede ser negativa.";
        return null;
    }

    /** Descuenta 1 del stock. Devuelve false si ya no hay. */
    public boolean reservar() {
        if (cantidadDisponible <= 0) return false;
        cantidadDisponible--;
        return true;
    }

    public void liberar() { cantidadDisponible++; }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public String getCodigoProyecto() { return codigoProyecto; }
    public int getCantidadDisponible() { return cantidadDisponible; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setCodigoProyecto(String c) { this.codigoProyecto = c; }
    public void setCantidadDisponible(int c) { this.cantidadDisponible = c; }

    @Override
    public String toString() { return nombre + " (" + Moneda.moneda(precio) + ")"; }
}
