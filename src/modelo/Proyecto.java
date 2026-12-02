package modelo;

import java.time.LocalDate;

/**
 * Un proyecto (condominio) contiene sus torres y sus unidades (arreglos de
 * objetos).
 */
public class Proyecto implements Validable {

    private String codigo;
    private String nombre;
    private String direccion;
    private String distrito;
    private int cantidadTorres;
    private int cantidadPisos;
    private LocalDate fechaEntrega;
    private Torre[] torres;
    private UnidadInmobiliaria[] unidades = new UnidadInmobiliaria[50];
    private int cantidadUnidades = 0;

    public Proyecto(String codigo, String nombre, String direccion, String distrito,
            int cantidadTorres, int cantidadPisos, LocalDate fechaEntrega) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.distrito = distrito;
        this.cantidadTorres = cantidadTorres;
        this.cantidadPisos = cantidadPisos;
        this.fechaEntrega = fechaEntrega;
        crearTorres(cantidadTorres);
    }

    private void crearTorres(int n) {
        Torre[] nuevas = new Torre[n];
        for (int i = 0; i < n; i++) {
            if (torres != null && i < torres.length) {
                nuevas[i] = torres[i]; // conserva el avance de las torres existentes
            } else {
                nuevas[i] = new Torre(String.valueOf((char) ('A' + i)));
            }
        }
        torres = nuevas;
    }

    @Override
    public String validar() {
        if (Texto.vacio(codigo)) {
            return "El código del proyecto es obligatorio.";
        }
        if (Texto.vacio(nombre)) {
            return "El nombre del condominio es obligatorio.";
        }
        if (Texto.vacio(direccion)) {
            return "La dirección es obligatoria.";
        }
        if (Texto.vacio(distrito)) {
            return "El distrito es obligatorio.";
        }
        if (cantidadTorres < 1 || cantidadTorres > 26) {
            return "La cantidad de torres debe estar entre 1 y 26.";
        }
        if (cantidadPisos < 1) {
            return "La cantidad de pisos debe ser al menos 1.";
        }
        if (fechaEntrega == null) {
            return "La fecha estimada de entrega es obligatoria.";
        }
        return null;
    }

    /**
     * Modifica los datos del proyecto sin perder torres ni unidades.
     */
    public String actualizar(String nombre, String direccion, String distrito,
            int torres, int pisos, LocalDate fechaEntrega) {
        if (Texto.vacio(nombre)) {
            return "El nombre del condominio es obligatorio.";
        }
        if (Texto.vacio(direccion)) {
            return "La dirección es obligatoria.";
        }
        if (Texto.vacio(distrito)) {
            return "El distrito es obligatorio.";
        }
        if (fechaEntrega == null) {
            return "La fecha estimada de entrega es obligatoria.";
        }
        if (torres < 1 || torres > 26) {
            return "La cantidad de torres debe estar entre 1 y 26.";
        }
        if (pisos < 1) {
            return "La cantidad de pisos debe ser al menos 1.";
        }
        for (int i = 0; i < cantidadUnidades; i++) {
            UnidadInmobiliaria u = unidades[i];
            if (u.getPiso() > pisos) {
                return "La unidad " + u.getCodigo() + " está en el piso " + u.getPiso()
                        + ": no se puede reducir a " + pisos + " pisos.";
            }
            if (buscarIndiceTorre(u.getTorre(), torres) < 0) {
                return "La unidad " + u.getCodigo() + " pertenece a la Torre " + u.getTorre()
                        + ": no se puede reducir a " + torres + " torres.";
            }
        }
        this.nombre = nombre;
        this.direccion = direccion;
        this.distrito = distrito;
        this.cantidadTorres = torres;
        this.cantidadPisos = pisos;
        this.fechaEntrega = fechaEntrega;
        crearTorres(torres);
        return null ;
    }

    private int buscarIndiceTorre(String nombreTorre, int limite) {
        for (int i = 0; i < limite; i++) {
            if (String.valueOf((char) ('A' + i)).equals(nombreTorre)) {
                return i;
            }
        }
        return -1;
    }

    public Torre buscarTorre(String nombreTorre) {
        for (int i = 0; i < torres.length; i++) {
            if (torres[i].getNombre().equals(nombreTorre)) {
                return torres[i];
            }
        }
        return null;
    }

    // ---------------- Unidades ----------------
    public String agregarUnidad(UnidadInmobiliaria u) {
        String err = u.validar();
        if (err != null) {
            return err;
        }
        if (buscarTorre(u.getTorre()) == null) {
            return "La Torre " + u.getTorre() + " no existe en este proyecto.";
        }
        if (u.getPiso() > cantidadPisos) {
            return "El piso " + u.getPiso() + " excede los " + cantidadPisos + " pisos del proyecto.";
        }
        if (buscarUnidad(u.getCodigo()) != null) {
            return "Ya existe una unidad con el código " + u.getCodigo() + " en este proyecto.";
        }
        if (cantidadUnidades == unidades.length) {
            UnidadInmobiliaria[] mayor = new UnidadInmobiliaria[unidades.length * 2];
            for (int i = 0; i < cantidadUnidades; i++) {
                mayor[i] = unidades[i];
            }
            unidades = mayor;
        }
        u.setCodigoProyecto(codigo);
        unidades[cantidadUnidades++] = u;
        return null;
    }

    public String modificarUnidad(String codigoOriginal, UnidadInmobiliaria nueva) {
        int idx = indiceUnidad(codigoOriginal);
        if (idx < 0) {
            return "La unidad no existe.";
        }
        if (!UnidadInmobiliaria.ESTU_DISPONIBLE.equals(unidades[idx].getEstado())) {
            return "Solo se puede modificar una unidad en estado Disponible.";
        }
        String err = nueva.validar();
        if (err != null) {
            return err;
        }
        if (buscarTorre(nueva.getTorre()) == null) {
            return "La Torre " + nueva.getTorre() + " no existe en este proyecto.";
        }
        if (nueva.getPiso() > cantidadPisos) {
            return "El piso " + nueva.getPiso() + " excede los " + cantidadPisos + " pisos del proyecto.";
        }
        for (int i = 0; i < cantidadUnidades; i++) {
            if (i != idx && unidades[i].getCodigo().equals(nueva.getCodigo())) {
                return "Ya existe una unidad con el código " + nueva.getCodigo() + " en este proyecto.";
            }
        }
        nueva.setCodigoProyecto(codigo);
        unidades[idx] = nueva;
        return null;
    }

    public String eliminarUnidad(String codigoUnidad) {
        int idx = indiceUnidad(codigoUnidad);
        if (idx < 0) {
            return "La unidad no existe.";
        }
        if (!UnidadInmobiliaria.ESTU_DISPONIBLE.equals(unidades[idx].getEstado())) {
            return "Solo se puede eliminar una unidad en estado Disponible.";
        }
        for (int i = idx; i < cantidadUnidades - 1; i++) {
            unidades[i] = unidades[i + 1];
        }
        unidades[--cantidadUnidades] = null;
        return null;
    }

    private int indiceUnidad(String codigoUnidad) {
        for (int i = 0; i < cantidadUnidades; i++) {
            if (unidades[i].getCodigo().equals(codigoUnidad)) {
                return i;
            }
        }
        return -1;
    }

    public UnidadInmobiliaria buscarUnidad(String codigoUnidad) {
        int idx = indiceUnidad(codigoUnidad);
        return idx < 0 ? null : unidades[idx];
    }

    public UnidadInmobiliaria[] getUnidades() {
        UnidadInmobiliaria[] copia = new UnidadInmobiliaria[cantidadUnidades];
        for (int i = 0; i < cantidadUnidades; i++) {
            copia[i] = unidades[i];
        }
        return copia;
    }

    /**
     * Cuenta unidades por estado. torre = null cuenta todo el proyecto.
     */
    public int contarPorEstado(String torre, String estado) {
        int n = 0;
        for (int i = 0; i < cantidadUnidades; i++) {
            boolean mismaTorre = torre == null || unidades[i].getTorre().equals(torre);
            if (mismaTorre && unidades[i].getEstado().equals(estado)) {
                n++;
            }
        }
        return n;
    }

    public int contarUnidades(String torre) {
        int n = 0;
        for (int i = 0; i < cantidadUnidades; i++) {
            if (torre == null || unidades[i].getTorre().equals(torre)) {
                n++;
            }
        }
        return n;
    }

    public double avanceGeneral() {
        double suma = 0;
        for (int i = 0; i < torres.length; i++) {
            suma += torres[i].avancePonderado();
        }
        return Moneda.redondear(suma / torres.length);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getDistrito() {
        return distrito;
    }

    public int getCantidadTorres() {
        return cantidadTorres;
    }

    public int getCantidadPisos() {
        return cantidadPisos;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public Torre[] getTorres() {
        return torres;
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
