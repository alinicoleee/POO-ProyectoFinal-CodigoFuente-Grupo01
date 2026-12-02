package gestion;

import modelo.Identificable;
public abstract class administrador_generico {
    protected Identificable[] lista;
    protected int cantidad;
    private int contador;

    protected administrador_generico(int capacidad) {
        lista = new Identificable[capacidad];
    }

    protected void agregar(Identificable objeto) {
        if (cantidad == lista.length) {
            Identificable[] nuevaLista = new Identificable[lista.length * 2];
            for (int i = 0; i < cantidad; i++) {
                nuevaLista[i] = lista[i];
            }
            lista = nuevaLista;
        }
        objeto.setCodigo(++contador);
        lista[cantidad++] = objeto;
    }

    protected void reemplazar(int posicion, Identificable nuevo) {
        nuevo.setCodigo(lista[posicion].getCodigo());
        lista[posicion] = nuevo;
    }

    protected void eliminarEn(int posicion) {
        for (int i = posicion; i < cantidad - 1; i++) {
            lista[i] = lista[i + 1];
        }
        lista[--cantidad] = null;
    }

    public abstract Identificable[] getTodos();

    public int getCantidad() {
        return cantidad;
    }
}
