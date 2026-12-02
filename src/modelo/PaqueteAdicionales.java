package modelo;

/** Paquete promocional: su precio es CERRADO, no se recalcula con la suma de sus adicionales. */
public class PaqueteAdicionales implements Validable {
    private String nombre;
    private String codigoProyecto;
    private Adicional[] items;       // un adicional puede repetirse (ej. 2 estacionamientos)
    private double precioPromocional;

    public PaqueteAdicionales(String nombre, String codigoProyecto, Adicional[] items, double precioPromocional) {
        this.nombre = nombre;
        this.codigoProyecto = codigoProyecto;
        this.items = items;
        this.precioPromocional = precioPromocional;
    }

    @Override
    public String validar() {
        if (Texto.vacio(nombre)) return "El nombre del paquete es obligatorio.";
        if (items == null || items.length == 0) return "El paquete debe incluir al menos un adicional.";
        if (precioPromocional <= 0) return "El precio promocional debe ser mayor que 0.";
        return null;
    }

    public boolean contiene(Adicional a) {
        for (int i = 0; i < items.length; i++) {
            if (items[i] == a) return true;
        }
        return false;
    }

    public String getNombre() { return nombre; }
    public String getCodigoProyecto() { return codigoProyecto; }
    public Adicional[] getItems() { return items; }
    public double getPrecioPromocional() { return precioPromocional; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setItems(Adicional[] items) { this.items = items; }
    public void setPrecioPromocional(double p) { this.precioPromocional = p; }

    @Override
    public String toString() { return nombre + " (" + Moneda.moneda(precioPromocional) + ")"; }
}
