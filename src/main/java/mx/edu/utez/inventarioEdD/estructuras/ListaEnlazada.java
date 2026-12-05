package mx.edu.utez.inventarioEdD.estructuras;

public class ListaEnlazada<T> {
    private Nodo<T> inicio;
    private int tamano;

    public void agregarAlFinal(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);

        if (inicio == null) {

            inicio = nuevo;
        } else {

            Nodo<T> actual = inicio;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            actual.siguiente = nuevo;
        }

        tamano++;
    }

    public void agregarAlInicio(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        nuevo.siguiente = inicio;
        inicio = nuevo;
        tamano++;
    }

    public T obtener(int posicion) {
        if (posicion < 0 || posicion >= tamano) {
            return null;
        }

        Nodo<T> actual = inicio;
        for (int i = 0; i < posicion; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }


    public boolean reemplazar(int posicion, T nuevo) {
        if (posicion < 0 || posicion >= tamano) {
            return false;
        }

        Nodo<T> actual = inicio;
        for (int i = 0; i < posicion; i++) {
            actual = actual.siguiente;
        }
        actual.dato = nuevo;
        return true;
    }

    public T eliminarPrimero() {
        if (inicio == null) {
            return null;
        }

        T dato = inicio.dato;
        inicio = inicio.siguiente;
        tamano--;
        return dato;
    }

    public T eliminarUltimo() {
        if (inicio == null) {
            return null;
        }

        if (inicio.siguiente == null) {
            return eliminarPrimero();
        }

        Nodo<T> actual = inicio;
        while (actual.siguiente.siguiente != null) {
            actual = actual.siguiente;
        }

        T dato = actual.siguiente.dato;
        actual.siguiente = null;
        tamano--;
        return dato;
    }

    public T eliminarEn(int posicion) {
        if (posicion < 0 || posicion >= tamano) {
            return null;
        }

        if (posicion == 0) {
            return eliminarPrimero();
        }

        Nodo<T> anterior = inicio;
        for (int i = 0; i < posicion - 1; i++) {
            anterior = anterior.siguiente;
        }

        Nodo<T> eliminado = anterior.siguiente;
        anterior.siguiente = eliminado.siguiente;
        tamano--;
        return eliminado.dato;
    }

    public int getTamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return inicio == null;
    }

    public Nodo<T> getInicio() {
        return inicio;
    }
}