package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Una línea del cronograma de pagos de una venta. */
public class Cuota {
    public static final String TIPO_SEPARACION = "SEPARACION";
    public static final String TIPO_INICIAL = "INICIAL";
    public static final String TIPO_CUOTA = "CUOTA";
    public static final String TIPO_BANCO = "DESEMBOLSO BANCO";
    private static final double TASA_MORA_DIARIA = 0.0005;

    private int numero;
    private String tipo;      // SEPARACION, INICIAL, CUOTA, DESEMBOLSO BANCO
    private String concepto;
    private double monto;
    private LocalDate fechaVencimiento;
    private boolean pagada;
    private LocalDate fechaPago;
    private double moraPagada;

    public Cuota(int numero, String tipo, String concepto, double monto, LocalDate fechaVencimiento) {
        this.numero = numero;
        this.tipo = tipo;
        this.concepto = concepto;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
    }

    /** El desembolso del banco no cuenta como cuota vencida del cliente. */
    public boolean estaVencida(LocalDate hoy) {
        return !pagada && !TIPO_BANCO.equals(tipo)
                && !TIPO_SEPARACION.equals(tipo) && hoy.isAfter(fechaVencimiento);
    }

    public long diasAtraso(LocalDate hoy) {
        if (!estaVencida(hoy)) return 0;
        return ChronoUnit.DAYS.between(fechaVencimiento, hoy);
    }

    public double calcularMora(LocalDate hoy) {
        return Moneda.redondear(monto * TASA_MORA_DIARIA * diasAtraso(hoy));
    }

    public void marcarPagada(LocalDate fecha, double mora) {
        this.pagada = true;
        this.fechaPago = fecha;
        this.moraPagada = mora;
    }

    public int getNumero() { return numero; }
    public String getTipo() { return tipo; }
    public String getConcepto() { return concepto; }
    public double getMonto() { return monto; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public boolean isPagada() { return pagada; }
    public LocalDate getFechaPago() { return fechaPago; }
    public double getMoraPagada() { return moraPagada; }

    @Override
    public String toString() {
        return concepto + " · " + fechaVencimiento + " · " + Moneda.moneda(monto)
                + (pagada ? " · Pagada" : " · Pendiente");
    }
}