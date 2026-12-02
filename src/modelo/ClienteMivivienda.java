package modelo;

public class ClienteMivivienda extends Cliente {
    public static final String MODAL_MIVIVIENDA = "Crédito Mivivienda";
    private static final double INICIAL_MIN_MIVIVIENDA = 0.10;
    private static final double VALOR_MAX_MIVIVIENDA = 464200;
    private static final double BONO_BUEN_PAGADOR = 25700;


    public ClienteMivivienda(String dni, String nombres, String apellidos, String estadoCivil, String conyugeDni,
                             String conyugeNombres, String telefono, String correo, double ingresoFamiliar) {
        super(dni, nombres, apellidos, estadoCivil, conyugeDni, conyugeNombres, telefono, correo, ingresoFamiliar);
    }

    @Override
    public String getModalidad() { return MODAL_MIVIVIENDA; }

    /** Bono del Buen Pagador: solo si la unidad no supera el valor máximo permitido. */
    @Override
    public double calcularDescuento(double precioUnidad, double precioBruto) {
        if (precioUnidad <= VALOR_MAX_MIVIVIENDA) {
            return BONO_BUEN_PAGADOR;
        }
        return 0;
    }

    @Override
    public double getPorcentajeInicialMinimo() { return INICIAL_MIN_MIVIVIENDA; }

    @Override
    public double getPorcentajeBanco() { return PORCENTAJE_BANCO; }
}
