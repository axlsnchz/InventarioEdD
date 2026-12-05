package mx.edu.utez.inventarioEdD.estructuras;

/**
 * Cola de registro (FIFO: el primero que entra es el primero que sale).
 * En el proyecto se usa para registrar productos nuevos en orden de llegada:
 * cada producto entra a la cola y luego se guarda en la base de datos.
 */
public class Cola<T> {
    private Nodo<T> inicio;   // primer nodo (el siguiente en salir)
    private Nodo<T> fin;      // último nodo (el último en entrar)
    private int tamano;       // cuántos elementos hay en la cola

    // Agrega un dato al final de la cola
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);

        if (fin == null) {
            // La cola estaba vacía: el nuevo nodo es inicio y fin a la vez
            inicio = fin = nuevo;
        } else {
            // Se enlaza después del último y pasa a ser el nuevo fin
            fin.siguiente = nuevo;
            fin = nuevo;
        }

        tamano++;
    }

    // Saca y devuelve el dato del inicio (null si la cola está vacía)
    public T desencolar() {
        if (inicio == null) {
            return null;
        }

        T dato = inicio.dato;
        inicio = inicio.siguiente;

        // Si ya no quedan nodos, también se limpia el fin
        if (inicio == null) fin = null;
        tamano--;

        return dato;
    }

    // Muestra el dato del inicio sin sacarlo (null si está vacía)
    public T peek() {
        return inicio == null ? null : inicio.dato;
    }

    public boolean isEmpty() {
        return inicio == null;
    }

    // Getter manual (antes lo generaba Lombok)
    public int getTamano() {
        return tamano;
    }
}
