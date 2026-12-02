package modelo;

/** Redondeo y presentación de importes. */
public final class Moneda {
    private Moneda() {}

    public static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public static String moneda(double v) {
        return String.format("S/ %,.2f", v);
    }
}
