package gestion;

import modelo.Cliente;

/** Arreglo de clientes (RF03). */
public class administrador_clientes extends administrador_generico {
    public administrador_clientes() {
        super(20);
    }

    public String registrar(Cliente c) {
        String err = c.validar();
        if (err != null) return err;
        if (buscarPorDni(c.getDni()) != null) return "Ya existe un cliente con el DNI " + c.getDni() + ".";
        agregar(c);
        return null;
    }

    public String modificar(String dniOriginal, Cliente nuevo) {
        int posicion = indiceDe(dniOriginal); //num indice idx posicion del 0 a +//
        if (posicion < 0) return "El cliente no existe.";
        String err = nuevo.validar();
        if (err != null) return err;
        for (int i = 0; i < cantidad; i++) {
            if (i != posicion && obtener(i).getDni().equals(nuevo.getDni()))
                return "Ya existe un cliente con el DNI " + nuevo.getDni() + ".";
        }
        reemplazar(posicion, nuevo);
        return null;
    }

    public String eliminar(String dni) {
        int posicion = indiceDe(dni);
        if (posicion < 0) return "El cliente no existe.";
        eliminarEn(posicion);
        return null;
    }

    private int indiceDe(String dni) {
        for (int i = 0; i < cantidad; i++) {
            Cliente actual = obtener(i);
            if (actual.getDni().equals(dni)) {
                return i;
            }
        }
        return -1; // Devuelve -1 si terminó de buscar y no lo encontró
    }

    public Cliente buscarPorDni(String dni) {
        int posicion = indiceDe(dni);
        if (posicion < 0) {
            return null;
        } else {
            return obtener(posicion);
        }
    }

    private Cliente obtener(int posicion) {
        return (Cliente) lista[posicion];
    }

    @Override
    public Cliente[] getTodos() {
        Cliente[] copia = new Cliente[cantidad];
        for (int i = 0; i < cantidad; i++) {
            copia[i] = obtener(i);
        }
        return copia;
    }
}
