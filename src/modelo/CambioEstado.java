package modelo;

import java.time.LocalDate;

/** Registro del historial de estados de una venta. */
public class CambioEstado {
    private LocalDate fecha;
    private String estadoAnterior;
    private String estadoNuevo;
    private String motivo;

    public CambioEstado(LocalDate fecha, String estadoAnterior, String estadoNuevo, String motivo) {
        this.fecha = fecha;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.motivo = motivo;
    }

    public LocalDate getFecha() { return fecha; }
    public String getEstadoAnterior() { return estadoAnterior; }
    public String getEstadoNuevo() { return estadoNuevo; }
    public String getMotivo() { return motivo; }
}
