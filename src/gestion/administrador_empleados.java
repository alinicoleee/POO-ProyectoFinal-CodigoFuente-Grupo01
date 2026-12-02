package gestion;

import modelo.Empleado;
import modelo.IngenieroResidente;

/** Guarda los empleados en un ARREGLO de objetos (RF01). */
public class administrador_empleados extends administrador_generico {
    public administrador_empleados() {
        super(20);
    }

    public String registrar(Empleado e) {
        String err = e.validar();
        if (err != null) return err;
        if (buscarPorDni(e.getDni()) != null) return "Ya existe un empleado con el DNI " + e.getDni() + ".";
        if (buscarPorUsuario(e.getUsuario()) != null) return "Ya existe un empleado con el usuario " + e.getUsuario() + ".";
        agregar(e);
        return null;
    }

    public String modificar(String dniOriginal, Empleado nuevo) {
        int idx = indiceDe(dniOriginal);
        if (idx < 0) return "El empleado no existe.";
        String err = nuevo.validar();
        if (err != null) return err;
        for (int i = 0; i < cantidad; i++) {
            if (i == idx) continue;
            if (obtener(i).getDni().equals(nuevo.getDni())) return "Ya existe un empleado con el DNI " + nuevo.getDni() + ".";
            if (obtener(i).getUsuario().equals(nuevo.getUsuario())) return "Ya existe un empleado con el usuario " + nuevo.getUsuario() + ".";
        }
        // si sigue siendo ingeniero, conserva su contador de avances
        if (obtener(idx) instanceof IngenieroResidente && nuevo instanceof IngenieroResidente) {
            ((IngenieroResidente) nuevo).setRegistrosAvance(((IngenieroResidente) obtener(idx)).getRegistrosAvance());
        }
        reemplazar(idx, nuevo);
        return null;
    }

    public String eliminar(String dni) {
        int idx = indiceDe(dni);
        if (idx < 0) return "El empleado no existe.";
        eliminarEn(idx);
        return null;
    }

    /** Autenticación (RF09): devuelve el empleado o null si las credenciales son incorrectas. */
    public Empleado autenticar(String usuario, String clave) {
        for (int i = 0; i < cantidad; i++) {
            if (obtener(i).credencialesCorrectas(usuario, clave)) return obtener(i);
        }
        return null;
    }

    public Empleado buscarPorDni(String dni) {
        int posicion = indiceDe(dni);
        if (posicion < 0) {
            return null;
        } else {
            return obtener(posicion);
        }
    }


    public Empleado buscarPorUsuario(String usuario) {
        for (int i = 0; i < cantidad; i++) {
            if (obtener(i).getUsuario().equals(usuario)) return obtener(i);
        }
        return null;
    }

    private int indiceDe(String dni) {
        for (int i = 0; i < cantidad; i++) {
            if (obtener(i).getDni().equals(dni)) return i;
        }
        return -1;
    }

    private Empleado obtener(int posicion) {
        return (Empleado) lista[posicion];
    }

    @Override
    public Empleado[] getTodos() {
        Empleado[] copia = new Empleado[cantidad];
        for (int i = 0; i < cantidad; i++) {
            copia[i] = obtener(i);
        }
        return copia;
    }
}
