package modelo;

/** Clase abstracta base de todos los empleados. */
public abstract class Empleado extends Persona implements Validable {
    private String usuario;
    private String clave;

    public Empleado(String dni, String nombre, String apellido, String usuario, String clave) {
        super(dni, nombre, apellido);
        this.usuario = usuario;
        this.clave = clave;
    }

    /** Cada subclase devuelve su rol. */
    public abstract String getRol();

    /** Cada subclase decide a qué módulos puede entrar (RF09). */
    public abstract boolean puedeAcceder(String modulo);

    protected boolean contiene(String[] modulos, String modulo) {
        for (int i = 0; i < modulos.length; i++) {
            if (modulos[i].equals(modulo)) {
                return true;
            }
        }
        return false;
    }

    public boolean credencialesCorrectas(String u, String c) {
        return usuario.equals(u) && clave.equals(c);
    }

    @Override
    public String validar() {
        if (Texto.vacio(dni) || !Texto.soloDigitos(dni) || dni.length() != 8)
            return "El DNI debe tener 8 dígitos numéricos.";
        if (Texto.vacio(nombre)) return "Los nombres son obligatorios.";
        if (Texto.vacio(apellido)) return "Los apellidos son obligatorios.";
        if (Texto.vacio(usuario)) return "El usuario es obligatorio.";
        if (Texto.vacio(clave)) return "La contraseña es obligatoria.";
        return null;
    }

    public String getNombreCompleto() { return nombre + " " + apellido; }
    public String getNombres() { return nombre; }
    public String getApellidos() { return apellido; }
    public String getUsuario() { return usuario; }
    public String getClave() { return clave; }
    public void setNombres(String nombre) { this.nombre = nombre; }
    public void setApellidos(String apellido) { this.apellido = apellido; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public void setClave(String clave) { this.clave = clave; }

    @Override
    public String toString() { return getNombreCompleto() + " (" + getRol() + ")"; }
}
