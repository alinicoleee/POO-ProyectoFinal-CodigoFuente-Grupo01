package modelo;

public class IngenieroResidente extends Empleado {
    public static final String ROL_INGENIERO = "Ingeniero Residente";

    private static final String[] MODULOS = {
        "AVANCE", "ENTREGA", "POSTVENTA",
        "VISTA_TORRES"
    };

    private String cip;
    private String codigoProyecto;
    private int registrosAvance; // cuántos avances ha registrado (para reportes)

    public IngenieroResidente(String dni, String nombres, String apellidos, String usuario,
                              String clave, String cip, String codigoProyecto) {
        super(dni, nombres, apellidos, usuario, clave);
        this.cip = cip;
        this.codigoProyecto = codigoProyecto;
    }

    @Override
    public String getRol() { return ROL_INGENIERO; }

    @Override
    public boolean puedeAcceder(String modulo) { return contiene(MODULOS, modulo); }

    @Override
    public String validar() {
        String err = super.validar();
        if (err != null) return err;
        if (Texto.vacio(cip)) return "El número de colegiatura (CIP) es obligatorio para ingenieros.";
        if (Texto.vacio(codigoProyecto)) return "Debe asignar un proyecto al ingeniero.";
        return null;
    }

    public void sumarRegistroAvance() { registrosAvance++; }

    public String getCip() { return cip; }
    public String getCodigoProyecto() { return codigoProyecto; }
    public int getRegistrosAvance() { return registrosAvance; }
    public void setCip(String cip) { this.cip = cip; }
    public void setCodigoProyecto(String codigoProyecto) { this.codigoProyecto = codigoProyecto; }
    public void setRegistrosAvance(int n) { this.registrosAvance = n; }
}
