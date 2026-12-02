package gestion;

import modelo.Adicional;
import modelo.PaqueteAdicionales;

/**
 * Arreglos de adicionales y de paquetes promocionales (RF04).
 */
public class administrador_adicionales {

    private Adicional[] adicionales = new Adicional[20];
    private int cantAdicionales = 0;
    private PaqueteAdicionales[] paquetes = new PaqueteAdicionales[10];
    private int cantPaquetes = 0;

    // ---------------- Adicionales ----------------
    public String registrarAdicional(Adicional a) {
        String err = a.validar();
        if (err != null) {
            return err;
        }
        if (buscarAdicional(a.getCodigo()) != null) {
            return "Ya existe un adicional con el código " + a.getCodigo() + ".";
        }
        if (cantAdicionales == adicionales.length) {
            Adicional[] mayor = new Adicional[adicionales.length * 2];
            for (int i = 0; i < cantAdicionales; i++) {
                mayor[i] = adicionales[i];
            }
            adicionales = mayor;
        }
        adicionales[cantAdicionales] = a;
        cantAdicionales = cantAdicionales + 1;
        return null;
    }

    /**
     * // Cambia los datos del mismo objeto, para que los paquetes que lo usan se actualicen solos.//
     */
    public String modificarAdicional(String codigo, String nombre, double precio, String codigoProyecto, int cantidad) {
        Adicional a = buscarAdicional(codigo);
        if (a == null) {
            return "El adicional no existe.";
        }
        Adicional prueba = new Adicional(codigo, nombre, precio, codigoProyecto, cantidad);
        String err = prueba.validar();
        if (err != null) {
            return err;
        }
        a.setNombre(nombre);
        a.setPrecio(precio);
        a.setCodigoProyecto(codigoProyecto);
        a.setCantidadDisponible(cantidad);
        return null;
    }

    public String eliminarAdicional(String codigo) {
        int posicion = -1;
        for (int i = 0; i < cantAdicionales; i++) {
            if (adicionales[i].getCodigo().equals(codigo)) {
                posicion = i;
                break;
            }
        }
        if (posicion < 0) {
            return "El adicional no existe.";
        }
        for (int i = 0; i < cantPaquetes; i++) {
            if (paquetes[i].contiene(adicionales[posicion])) {
                return "No se puede eliminar: forma parte del paquete " + paquetes[i].getNombre() + ".";
            }
        }
        for (int i = posicion; i < cantAdicionales - 1; i++) {
            adicionales[i] = adicionales[i + 1];
        }
        cantAdicionales = cantAdicionales - 1;
        adicionales[cantAdicionales] = null;
        return null;
    }

    public Adicional buscarAdicional(String codigo) {
        for (int i = 0; i < cantAdicionales; i++) {
            if (adicionales[i].getCodigo().equals(codigo)) {
                return adicionales[i];
            }
        }
        return null;
    }

    public Adicional[] getAdicionales() {
        Adicional[] copia = new Adicional[cantAdicionales];
        for (int i = 0; i < cantAdicionales; i++) {
            copia[i] = adicionales[i];
        }
        return copia;
    }

    /**
     * Adicionales de un proyecto específico.
     */
    public Adicional[] getAdicionalesDeProyecto(String codigoProyecto) {
        int n = 0;
        for (int i = 0; i < cantAdicionales; i++) {
            if (adicionales[i].getCodigoProyecto().equals(codigoProyecto)) {
                n++;
            }
        }
        Adicional[] res = new Adicional[n];
        int k = 0;
        for (int i = 0; i < cantAdicionales; i++) {
            if (adicionales[i].getCodigoProyecto().equals(codigoProyecto)) {
                res[k] = adicionales[i];
                k = k + 1;
            }
        }
        return res;
    }

    // ---------------- Paquetes ----------------
    public String registrarPaquete(PaqueteAdicionales p) {
        String err = p.validar();
        if (err != null) {
            return err;
        }
        if (buscarPaquete(p.getNombre()) != null) {
            return "Ya existe un paquete con el nombre " + p.getNombre() + ".";
        }
        if (cantPaquetes == paquetes.length) {
            PaqueteAdicionales[] mayor = new PaqueteAdicionales[paquetes.length * 2];
            for (int i = 0; i < cantPaquetes; i++) {
                mayor[i] = paquetes[i];
            }
            paquetes = mayor;
        }
        paquetes[cantPaquetes] = p;
        cantPaquetes = cantPaquetes + 1;
        return null;
    }

    public String modificarPaquete(String nombre, Adicional[] items, double precioPromocional) {
        PaqueteAdicionales p = buscarPaquete(nombre);
        if (p == null) {
            return "El paquete no existe.";
        }
        PaqueteAdicionales prueba = new PaqueteAdicionales(nombre, p.getCodigoProyecto(), items, precioPromocional);
        String err = prueba.validar();
        if (err != null) {
            return err;
        }
        p.setItems(items);
        p.setPrecioPromocional(precioPromocional);
        return null;
    }

    public String eliminarPaquete(String nombre) {
        int posicion = -1;
        for (int i = 0; i < cantPaquetes; i++) {
            if (paquetes[i].getNombre().equals(nombre)) {
                posicion = i;
                break;
            }
        }
        if (posicion < 0) {
            return "El paquete no existe.";
        }
        for (int i = posicion; i < cantPaquetes - 1; i++) {
            paquetes[i] = paquetes[i + 1];
        }
        cantPaquetes = cantPaquetes - 1;
        paquetes[cantPaquetes] = null;
        return null;
    }

    public PaqueteAdicionales buscarPaquete(String nombre) {
        for (int i = 0; i < cantPaquetes; i++) {
            if (paquetes[i].getNombre().equals(nombre)) {
                return paquetes[i];
            }
        }
        return null;
    }

    public PaqueteAdicionales[] getPaquetes() {
        PaqueteAdicionales[] copia = new PaqueteAdicionales[cantPaquetes];
        for (int i = 0; i < cantPaquetes; i++) {
            copia[i] = paquetes[i];
        }
        return copia;
    }
}
