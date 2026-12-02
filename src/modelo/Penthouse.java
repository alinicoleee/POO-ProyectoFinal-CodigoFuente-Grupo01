package modelo;

public class Penthouse extends UnidadInmobiliaria {
    private static final double RECARGO_VISTA_EXTERIOR_PH = 0.15;
    private static final double RECARGO_VISTA_INTERIOR_PH = 0.05;
    private static final double FACTOR_AZOTEA_PH = 0.80;


    /** En el Penthouse, el "área libre" es la azotea privada. */
    public Penthouse(String codigo, String torre, int piso, double areaTechada, double areaAzotea,
                     int dormitorios, String vista, double precioM2) {
        super(codigo, torre, piso, areaTechada, areaAzotea, dormitorios, vista, precioM2);
    }

    /** Recargo premium por vista + azotea privada. */
    @Override
    public double calcularPrecio() {
        double recargoVista = UnidadInmobiliaria.VISTA_EXTERIOR.equals(getVista())
                ? RECARGO_VISTA_EXTERIOR_PH : RECARGO_VISTA_INTERIOR_PH;
        double azotea = getAreaLibre() * getPrecioM2() * FACTOR_AZOTEA_PH;
        return Moneda.redondear(precioBase() * (1 + recargoVista) + azotea);
    }

    @Override
    public String getTipo() { return "Penthouse"; }
}
