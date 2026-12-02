package modelo;

import java.time.LocalDate;

public class RegistroAvance {
    private final String dni;
    private final String ingeniero;
    private final String partida;
    private final double porcentaje;
    private final LocalDate fecha;

    public RegistroAvance(String dni, String ingeniero, String partida, double porcentaje, LocalDate fecha) {
        this.dni = dni;
        this.ingeniero = ingeniero;
        this.partida = partida;
        this.porcentaje = porcentaje;
        this.fecha = fecha;
    }

    public String getDni() { return dni; }
    public String getIngeniero() { return ingeniero; }
    public String getPartida() { return partida; }
    public double getPorcentaje() { return porcentaje; }
    public LocalDate getFecha() { return fecha; }
}
