package modelo;

public class Flat extends UnidadInmobiliaria {
    private static final int PISO_INICIO_RECARGO = 5;
    private static final double RECARGO_POR_PISO = 0.01;


    public Flat(String codigo, String torre, int piso, double areaTechada, double areaLibre,
                int dormitorios, String vista, double precioM2) {
        super(codigo, torre, piso, areaTechada, areaLibre, dormitorios, vista, precioM2);
    }

    /** Recargo por cada piso a partir del quinto. */
    @Override
    public double calcularPrecio() {
        int pisosConRecargo = 0;
        if (getPiso() >= PISO_INICIO_RECARGO) {
            pisosConRecargo = getPiso() - PISO_INICIO_RECARGO + 1;
        }
        double precio = precioBase() * (1 + RECARGO_POR_PISO * pisosConRecargo);
        return Moneda.redondear(precio);
    }

    @Override
    public String getTipo() { return "Flat"; }
}
