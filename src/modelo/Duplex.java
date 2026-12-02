package modelo;

public class Duplex extends UnidadInmobiliaria {
    private static final double FACTOR_TERRAZA_DUPLEX = 0.50;


    /** En el Dúplex, el "área libre" es la terraza. */
    public Duplex(String codigo, String torre, int piso, double areaTechada, double areaTerraza,
                  int dormitorios, String vista, double precioM2) {
        super(codigo, torre, piso, areaTechada, areaTerraza, dormitorios, vista, precioM2);
    }

    /** La terraza se valoriza al 50% del precio por m2. */
    @Override
    public double calcularPrecio() {
        double terraza = getAreaLibre() * getPrecioM2() * FACTOR_TERRAZA_DUPLEX;
        return Moneda.redondear(precioBase() + terraza);
    }

    @Override
    public String getTipo() { return "Dúplex"; }
}
