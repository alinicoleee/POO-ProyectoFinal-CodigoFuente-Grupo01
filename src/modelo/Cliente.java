package modelo;

/**
 * Clase abstracta: cada modalidad de compra aplica sus condiciones
 * (polimorfismo).
 */
public abstract class Cliente extends Persona implements Validable {

    protected static final double PORCENTAJE_BANCO = 0.80;

    private String estadoCivil;
    private String conyugeDni;
    private String conyugeNombres;
    private String telefono;
    private String correo;
    private double ingresoFamiliar;

    public Cliente(String dni, String nombre, String apellido, String estadoCivil, String conyugeDni,
            String conyugeNombres, String telefono, String correo, double ingresoFamiliar) {
        super(dni, nombre, apellido);
        this.estadoCivil = estadoCivil;
        this.conyugeDni = conyugeDni;
        this.conyugeNombres = conyugeNombres;
        this.telefono = telefono;
        this.correo = correo;
        this.ingresoFamiliar = ingresoFamiliar;
    }

    // ----- Métodos polimórficos -----
    public abstract String getModalidad();

    /**
     * Monto a descontar del precio bruto (descuento por contado o bono
     * Mivivienda).
     */
    public abstract double calcularDescuento(double precioUnidad, double precioBruto);

    public abstract double getPorcentajeInicialMinimo();

    /**
     * Porcentaje del total que desembolsa el banco (0 si es contado).
     */
    public abstract double getPorcentajeBanco();

    public double cuotaInicialMinima(double total) {
        return Moneda.redondear(total * getPorcentajeInicialMinimo());
    }

    public boolean tieneConyuge() {
        return "Casado".equalsIgnoreCase(estadoCivil) || "Conviviente".equalsIgnoreCase(estadoCivil);
    }

    @Override
    public String validar() {
        if (Texto.vacio(dni) || !Texto.soloDigitos(dni) || dni.length() != 8) {
            return "El DNI debe tener 8 dígitos numéricos.";
        }
        if (Texto.vacio(nombre)) {
            return "Los nombres son obligatorios.";
        }
        if (Texto.vacio(apellido)) {
            return "Los apellidos son obligatorios.";
        }
        if (Texto.vacio(estadoCivil)) {
            return "El estado civil es obligatorio.";
        }
        if (tieneConyuge()) {
            if (Texto.vacio(conyugeDni) || !Texto.soloDigitos(conyugeDni) || conyugeDni.length() != 8) {
                return "El DNI del cónyuge debe tener 8 dígitos numéricos.";
            }
            if (Texto.vacio(conyugeNombres)) {
                return "Los nombres del cónyuge son obligatorios.";
            }
        }
        if (Texto.vacio(telefono) || !Texto.soloDigitos(telefono) || telefono.length() != 9) {
            return "El teléfono debe tener 9 dígitos.";
        }
        if (Texto.vacio(correo) || !correo.contains("@") || !correo.contains(".")) {
            return "El correo electrónico no es válido.";
        }
        if (ingresoFamiliar <= 0) {
            return "El ingreso mensual familiar debe ser mayor que 0.";
        }
        return null;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public String getNombres() {
        return nombre;
    }

    public String getApellidos() {
        return apellido;
    }

    public String getEstadoCivil() {
        return estadoCivil;
    }

    public String getConyugeDni() {
        return conyugeDni;
    }

    public String getConyugeNombres() {
        return conyugeNombres;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public double getIngresoFamiliar() {
        return ingresoFamiliar;
    }

    @Override
    public String toString() {
        return dni + " - " + getNombreCompleto();
    }
}
