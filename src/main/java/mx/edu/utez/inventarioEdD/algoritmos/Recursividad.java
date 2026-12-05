package mx.edu.utez.inventarioEdD.algoritmos;

import mx.edu.utez.inventarioEdD.estructuras.Nodo;
import mx.edu.utez.inventarioEdD.model.Producto;

/**
 * Algoritmos recursivos del proyecto.
 */
public class Recursividad {

    /**
     * Suma el valor en inventario (precio x stock) de todos los productos
     * a partir del nodo recibido, recorriendo la lista de forma recursiva.
     *
     * Caso base: si el nodo es nulo ya no hay productos, devuelve 0.
     * Caso recursivo: valor del producto actual + valor del resto de la lista.
     */
    public static double valorTotal(Nodo<Producto> nodo) {
        if (nodo == null) {
            return 0;
        }
        return nodo.dato.getValorEnInventario() + valorTotal(nodo.siguiente);
    }
}
