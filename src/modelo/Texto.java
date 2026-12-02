package modelo;

/** Validaciones comunes de texto. */
public final class Texto {
    private Texto() {}

    public static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }
    public static boolean soloDigitos(String s) {
    if (vacio(s)) return false;
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        if (c < '0' || c > '9') return false;
    }
    return true;
    }
}
