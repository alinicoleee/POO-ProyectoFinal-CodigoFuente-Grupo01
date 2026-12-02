package modelo;

/** Una partida de obra (estructuras, albañilería, instalaciones, acabados). */
public class Partida {
    private String nombre;
    private double peso;    // 0.35 = 35% del avance total de la torre
    private double avance;  // 0 a 100

    public Partida(String nombre, double peso) {
        this.nombre = nombre;
        this.peso = peso;
        this.avance = 0;
    }

    public String getNombre() { return nombre; }
    public double getPeso() { return peso; }
    public double getAvance() { return avance; }
    public void setAvance(double avance) { this.avance = avance; }
}
