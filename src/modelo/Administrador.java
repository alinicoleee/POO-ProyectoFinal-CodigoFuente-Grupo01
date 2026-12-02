package modelo;

public class Administrador extends Empleado {
    public static final String ROL_ADMIN = "Administrador";

    private static final String[] MODULOS = {
        "PERSONAL", "PROYECTOS", "ADICIONALES",
        "REPORTES", "VISTA_TORRES"
    };

    public Administrador(String dni, String nombres, String apellidos, String usuario, String clave) {
        super(dni, nombres, apellidos, usuario, clave);
    }

    @Override
    public String getRol() { return ROL_ADMIN; }

    @Override
    public boolean puedeAcceder(String modulo) { return contiene(MODULOS, modulo); }
}
