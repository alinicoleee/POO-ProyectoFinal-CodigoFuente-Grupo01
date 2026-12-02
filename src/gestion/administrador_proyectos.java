package gestion;

import modelo.Proyecto;
import modelo.UnidadInmobiliaria;

/** Arreglo de proyectos (cada proyecto guarda su propio arreglo de unidades). RF02. */
public class administrador_proyectos {
    private Proyecto[] proyectos = new Proyecto[10];
    private int cantidad = 0;

    public String registrar(Proyecto p) {
        String err = p.validar();
        if (err != null) return err;
        if (buscar(p.getCodigo()) != null) return "Ya existe un proyecto con el código " + p.getCodigo() + ".";
        if (cantidad == proyectos.length) {
            Proyecto[] mayor = new Proyecto[proyectos.length * 2];
            for (int i = 0; i < cantidad; i++) mayor[i] = proyectos[i];
            proyectos = mayor;
        }
        proyectos[cantidad++] = p;
        return null;
    }

    public String eliminar(String codigo) {
        int idx = -1;
        for (int i = 0; i < cantidad; i++) {
            if (proyectos[i].getCodigo().equals(codigo)) idx = i;
        }
        if (idx < 0) return "El proyecto no existe.";
        UnidadInmobiliaria[] us = proyectos[idx].getUnidades();
        for (int i = 0; i < us.length; i++) {
            if (!UnidadInmobiliaria.ESTU_DISPONIBLE.equals(us[i].getEstado()))
                return "No se puede eliminar: la unidad " + us[i].getCodigo() + " ya está " + us[i].getEstado() + ".";
        }
        for (int i = idx; i < cantidad - 1; i++) proyectos[i] = proyectos[i + 1];
        proyectos[--cantidad] = null;
        return null;
    }

    public Proyecto buscar(String codigo) {
        for (int i = 0; i < cantidad; i++) {
            if (proyectos[i].getCodigo().equals(codigo)) return proyectos[i];
        }
        return null;
    }

    public Proyecto[] getTodos() {
        Proyecto[] copia = new Proyecto[cantidad];
        for (int i = 0; i < cantidad; i++) copia[i] = proyectos[i];
        return copia;
    }

    public int getCantidad() { return cantidad; }
}
