package modelo;

import java.time.LocalDate;

/** Observación de postventa (garantía) registrada por el ingeniero. */
public class ObservacionGarantia {
    private String descripcion;
    private LocalDate fechaRegistro;
    private boolean cerrada;
    private LocalDate fechaCierre;

    public ObservacionGarantia(String descripcion, LocalDate fechaRegistro) {
        this.descripcion = descripcion;
        this.fechaRegistro = fechaRegistro;
    }

    public void cerrar(LocalDate fecha) {
        this.cerrada = true;
        this.fechaCierre = fecha;
    }

    public String getDescripcion() { return descripcion; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public boolean isCerrada() { return cerrada; }
    public LocalDate getFechaCierre() { return fechaCierre; }
}
