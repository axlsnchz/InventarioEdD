package mx.edu.utez.inventarioEdD.estructuras;

/**
 * Pila genérica (LIFO: el último que entra es el primero que sale).
 * En el proyecto se usa para armar "agregados recientemente":
 * se apilan todos los productos y se desapilan los últimos.
 */
public class Pila<T> {
    private Nodo<T> tope;   // nodo de arriba (el siguiente en salir)
    private int tamano;     // cuántos elementos hay en la pila

    // Pone un dato arriba de la pila
    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = tope;   // el nuevo apunta al que era el tope
        tope = nuevo;             // el nuevo pasa a ser el tope
        tamano++;
    }

    // Quita y devuelve el dato de arriba (null si la pila está vacía)
    public T desapilar() {
        if (tope == null) {
            return null;
        }

        T dato = tope.dato;
        tope = tope.siguiente;
        tamano--;

        return dato;
    }

    // Muestra el dato de arriba sin quitarlo (null si está vacía)
    public T peek() {
        if (tope == null) {
            return null;
        }
        return tope.dato;
    }

    public boolean isEmpty() {
        return tope == null;
    }

    public int getTamano() {
        return tamano;
    }
}