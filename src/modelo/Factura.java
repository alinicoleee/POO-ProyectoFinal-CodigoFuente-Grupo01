package modelo;

import java.time.LocalDate;

public class Factura extends Comprobante {
    private String ruc;
    private String razonSocial;

    public Factura(int correlativo, LocalDate fecha, int numeroContrato, String codigoProyecto,
                   String clienteDni, String clienteNombre, String concepto, double montoCapital, double mora,
                   String ruc, String razonSocial) {
        super(correlativo, fecha, numeroContrato, codigoProyecto, clienteDni, clienteNombre, concepto, montoCapital, mora);
        this.ruc = ruc;
        this.razonSocial = razonSocial;
    }

    @Override
    public String getTipo() { return "Factura"; }

    @Override
    public String getSerie() { return "F001"; }

    public String getRuc() { return ruc; }
    public String getRazonSocial() { return razonSocial; }
}
