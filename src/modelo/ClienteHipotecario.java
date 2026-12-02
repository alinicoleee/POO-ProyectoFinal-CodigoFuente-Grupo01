package modelo;

public class ClienteHipotecario extends Cliente {
    public static final String MODAL_HIPOTECARIO = "Crédito Hipotecario";
    private static final double INICIAL_MIN_HIPOTECARIO = 0.10;


    public ClienteHipotecario(String dni, String nombres, String apellidos, String estadoCivil, String conyugeDni,
                              String conyugeNombres, String telefono, String correo, double ingresoFamiliar) {
        super(dni, nombres, apellidos, estadoCivil, conyugeDni, conyugeNombres, telefono, correo, ingresoFamiliar);
    }

    @Override
    public String getModalidad() { return MODAL_HIPOTECARIO; }

    /** El crédito hipotecario no da descuento. */
    @Override
    public double calcularDescuento(double precioUnidad, double precioBruto) { return 0; }

    @Override
    public double getPorcentajeInicialMinimo() { return INICIAL_MIN_HIPOTECARIO; }

    @Override
    public double getPorcentajeBanco() { return PORCENTAJE_BANCO; }
}
