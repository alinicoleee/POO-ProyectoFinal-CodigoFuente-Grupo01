package modelo;

import java.time.LocalDate;

/** Clase abstracta: Boleta y Factura. Implementa la interfaz Tributable (IGV). */
public abstract class Comprobante implements Tributable {
    private static final double TASA_IGV = 0.18;
    private static final double PORCENTAJE_GRAVADO = 0.50;
    static final double IGV_EFECTIVO = TASA_IGV * PORCENTAJE_GRAVADO;

    private int correlativo;
    private LocalDate fecha;
    private int numeroContrato;
    private String codigoProyecto;
    private String clienteDni;
    private String clienteNombre;
    private String concepto;
    private double montoCapital;   // parte del precio (incluye IGV)
    private double mora;           // interés moratorio (no lleva IGV)

    public Comprobante(int correlativo, LocalDate fecha, int numeroContrato, String codigoProyecto,
                       String clienteDni, String clienteNombre, String concepto,
                       double montoCapital, double mora) {
        this.correlativo = correlativo;
        this.fecha = fecha;
        this.numeroContrato = numeroContrato;
        this.codigoProyecto = codigoProyecto;
        this.clienteDni = clienteDni;
        this.clienteNombre = clienteNombre;
        this.concepto = concepto;
        this.montoCapital = montoCapital;
        this.mora = mora;
    }

    public abstract String getTipo();
    public abstract String getSerie();

    public String getNumero() {
        return getSerie() + "-" + String.format("%08d", correlativo);
    }

    /** El IGV solo grava la construcción (50% del precio): IGV efectivo = 9% del valor de venta. */
    @Override
    public double getSubtotal() {
        return Moneda.redondear(montoCapital / (1 + IGV_EFECTIVO));
    }

    @Override
    public double getIgv() {
        return Moneda.redondear(montoCapital - getSubtotal());
    }

    @Override
    public double getTotal() {
        return Moneda.redondear(montoCapital + mora);
    }

    public int getCorrelativo() { return correlativo; }
    public LocalDate getFecha() { return fecha; }
    public int getNumeroContrato() { return numeroContrato; }
    public String getCodigoProyecto() { return codigoProyecto; }
    public String getClienteDni() { return clienteDni; }
    public String getClienteNombre() { return clienteNombre; }
    public String getConcepto() { return concepto; }
    public double getMontoCapital() { return montoCapital; }
    public double getMora() { return mora; }
}
