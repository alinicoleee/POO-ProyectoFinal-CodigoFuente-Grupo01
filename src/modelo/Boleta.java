package modelo;

import java.time.LocalDate;

public class Boleta extends Comprobante {

    public Boleta(int correlativo, LocalDate fecha, int numeroContrato, String codigoProyecto,
                  String clienteDni, String clienteNombre, String concepto, double montoCapital, double mora) {
        super(correlativo, fecha, numeroContrato, codigoProyecto, clienteDni, clienteNombre, concepto, montoCapital, mora);
    }

    @Override
    public String getTipo() { return "Boleta"; }

    @Override
    public String getSerie() { return "B001"; }
}
