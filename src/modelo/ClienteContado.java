package modelo;

public class ClienteContado extends Cliente {
    public static final String MODAL_CONTADO = "Contado";
    private static final double DESCUENTO_CONTADO = 0.05;
    private static final double INICIAL_MIN_CONTADO = 0.30;


    public ClienteContado(String dni, String nombres, String apellidos, String estadoCivil, String conyugeDni,
                          String conyugeNombres, String telefono, String correo, double ingresoFamiliar) {
        super(dni, nombres, apellidos, estadoCivil, conyugeDni, conyugeNombres, telefono, correo, ingresoFamiliar);
    }

    @Override
    public String getModalidad() { return MODAL_CONTADO; }

    @Override
    public double calcularDescuento(double precioUnidad, double precioBruto) {
        return Moneda.redondear(precioBruto * DESCUENTO_CONTADO);
    }

    @Override
    public double getPorcentajeInicialMinimo() { return INICIAL_MIN_CONTADO; }

    @Override
    public double getPorcentajeBanco() { return 0; }
}
