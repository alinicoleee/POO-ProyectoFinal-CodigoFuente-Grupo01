package modelo;

/** Clase abstracta: cada tipo de unidad calcula su precio de forma distinta (polimorfismo). */
public abstract class UnidadInmobiliaria implements Validable {
    public static final String VISTA_EXTERIOR = "Exterior";
    public static final String VISTA_INTERIOR = "Interior";
    public static final String ESTU_DISPONIBLE = "Disponible";
    public static final String ESTU_SEPARADA = "Separada";
    public static final String ESTU_VENDIDA = "Vendida";
    public static final String ESTU_ENTREGADA = "Entregada";

    private String codigo;
    private String codigoProyecto; // lo asigna el Proyecto al agregarla
    private String torre;
    private int piso;
    private double areaTechada;
    private double areaLibre;
    private int dormitorios;
    private String vista;
    private double precioM2;
    private String estado;

    public UnidadInmobiliaria(String codigo, String torre, int piso, double areaTechada,
                              double areaLibre, int dormitorios, String vista, double precioM2) {
        this.codigo = codigo;
        this.torre = torre;
        this.piso = piso;
        this.areaTechada = areaTechada;
        this.areaLibre = areaLibre;
        this.dormitorios = dormitorios;
        this.vista = vista;
        this.precioM2 = precioM2;
        this.estado = ESTU_DISPONIBLE;
    }

    /** Método abstracto: se sobrescribe en Flat, Duplex y Penthouse. */
    public abstract double calcularPrecio();

    public abstract String getTipo();

    protected double precioBase() {
        return areaTechada * precioM2;
    }

    @Override
    public String validar() {
        if (Texto.vacio(codigo)) return "El código de la unidad es obligatorio.";
        if (Texto.vacio(torre)) return "La torre es obligatoria.";
        if (piso < 1) return "El piso debe ser mayor o igual a 1.";
        if (areaTechada <= 0) return "El área techada debe ser mayor que 0.";
        if (areaLibre < 0) return "El área libre no puede ser negativa.";
        if (dormitorios < 1) return "La unidad debe tener al menos 1 dormitorio.";
        if (precioM2 <= 0) return "El precio por m2 debe ser mayor que 0.";
        if (!VISTA_EXTERIOR.equals(vista) && !VISTA_INTERIOR.equals(vista))
            return "La vista debe ser Exterior o Interior.";
        return null;
    }

    public String getCodigo() { return codigo; }
    public String getCodigoProyecto() { return codigoProyecto; }
    public String getTorre() { return torre; }
    public int getPiso() { return piso; }
    public double getAreaTechada() { return areaTechada; }
    public double getAreaLibre() { return areaLibre; }
    public int getDormitorios() { return dormitorios; }
    public String getVista() { return vista; }
    public double getPrecioM2() { return precioM2; }
    public String getEstado() { return estado; }
    public void setCodigoProyecto(String c) { this.codigoProyecto = c; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return getTipo() + " " + codigo + " - Torre " + torre + ", piso " + piso;
    }
}
