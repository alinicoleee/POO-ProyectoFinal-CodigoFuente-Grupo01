package modelo;

/** Interfaz para los documentos que calculan IGV (comprobantes). */
public interface Tributable {
    double getSubtotal();
    double getIgv();
    double getTotal();
}
