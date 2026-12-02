package modelo;

/**
 * Interfaz: toda clase que se pueda validar devuelve un mensaje de error
 * (o null si todo está correcto).
 */
public interface Validable {
    String validar();
}
