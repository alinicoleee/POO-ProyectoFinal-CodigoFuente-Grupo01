package modelo;

import java.time.LocalDate;

public class Torre {
    private String nombre;
    private Partida[] partidas;
    private RegistroAvance[] historial = new RegistroAvance[8];
    private int cantidadRegistros;

    public String registrarAvance(int indice, double porcentaje, IngenieroResidente ingeniero,
                                 LocalDate fecha) {
        String error = registrarAvance(indice, porcentaje);
        if (error != null) return error;
        if (cantidadRegistros == historial.length) {
            RegistroAvance[] nuevoHistorial = new RegistroAvance[historial.length * 2];
            for (int i = 0; i < cantidadRegistros; i++) nuevoHistorial[i] = historial[i];
            historial = nuevoHistorial;
        }
        historial[cantidadRegistros++] = new RegistroAvance(ingeniero.getDni(), ingeniero.getNombreCompleto(),
                partidas[indice].getNombre(), porcentaje, fecha);
        return null;
    }

    public RegistroAvance[] getHistorialAvance() {
        RegistroAvance[] copia = new RegistroAvance[cantidadRegistros];
        for (int i = 0; i < cantidadRegistros; i++) copia[i] = historial[i];
        return copia;
    }

    public Torre(String nombre) {
        this.nombre = nombre;
        partidas = new Partida[4];
        partidas[0] = new Partida("Estructuras", 0.35);
        partidas[1] = new Partida("Albañilería", 0.25);
        partidas[2] = new Partida("Instalaciones", 0.20);
        partidas[3] = new Partida("Acabados", 0.20);
    }

    /** Avance ponderado = suma(avance de cada partida x su peso). */
    public double avancePonderado() {
        double total = 0;
        for (int i = 0; i < partidas.length; i++) {
            total += partidas[i].getAvance() * partidas[i].getPeso();
        }
        return Moneda.redondear(total);
    }

    public String registrarAvance(int indicePartida, double porcentaje) {
        if (indicePartida < 0 || indicePartida >= partidas.length) return "Partida inválida.";
        if (!Double.isFinite(porcentaje) || porcentaje < 0 || porcentaje > 100) return "El avance debe estar entre 0 y 100.";
        if (porcentaje < partidas[indicePartida].getAvance())
            return "El avance no puede ser menor al ya registrado ("
                    + partidas[indicePartida].getAvance() + "%).";
        partidas[indicePartida].setAvance(porcentaje);
        return null;
    }

    public String getNombre() { return nombre; }
    public Partida[] getPartidas() { return partidas; }
}
