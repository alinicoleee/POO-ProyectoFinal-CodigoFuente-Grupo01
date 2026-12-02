package modelo;

public class AsesorInmobiliario extends Empleado {
    public static final String ROL_ASESOR = "Asesor Inmobiliario";

    private static final String[] MODULOS = {
        "CLIENTES", "VENTAS", "PAGOS",
        "ESTADO_CUENTA", "VISTA_TORRES"
    };

    public AsesorInmobiliario(String dni, String nombres, String apellidos, String usuario, String clave) {
        super(dni, nombres, apellidos, usuario, clave);
    }

    @Override
    public String getRol() { return ROL_ASESOR; }

    @Override
    public boolean puedeAcceder(String modulo) { return contiene(MODULOS, modulo); }
}
