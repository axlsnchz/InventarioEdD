package mx.edu.utez.inventarioEdD.tad;

import mx.edu.utez.inventarioEdD.algoritmos.BusquedaBinaria;
import mx.edu.utez.inventarioEdD.algoritmos.OrdenamientoBurbuja;
import mx.edu.utez.inventarioEdD.algoritmos.Recursividad;
import mx.edu.utez.inventarioEdD.estructuras.ListaEnlazada;
import mx.edu.utez.inventarioEdD.estructuras.Nodo;
import mx.edu.utez.inventarioEdD.estructuras.Pila;
import mx.edu.utez.inventarioEdD.model.Producto;

import java.util.List;

/**
 * TAD Inventario: esconde la lista, la pila y los algoritmos.
 * Por fuera solo se ven agregar, buscar, actualizar, eliminar y listar.
 */
public class Inventario {

    private final ListaEnlazada<Producto> lista = new ListaEnlazada<>();

    // Mete los productos de la base de datos a la lista
    public void cargar(List<Producto> productos) {
        for (Producto p : productos) {
            lista.agregarAlFinal(p);
        }
    }

    public void agregar(Producto p) {
        lista.agregarAlFinal(p);
    }

    // Recorre los nodos y regresa el producto con ese id (null si no existe)
    public Producto buscarPorId(Long id) {
        Nodo<Producto> actual = lista.getInicio();
        while (actual != null) {
            if (actual.dato.getId().equals(id)) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public boolean actualizar(Producto p) {
        int pos = posicionDe(p.getId());
        if (pos == -1) {
            return false;
        }
        return lista.reemplazar(pos, p);
    }

    public boolean eliminar(Long id) {
        int pos = posicionDe(id);
        if (pos == -1) {
            return false;
        }
        lista.eliminarEn(pos);
        return true;
    }

    // Regresa en qué posición de la lista está el id (-1 si no está)
    private int posicionDe(Long id) {
        Nodo<Producto> actual = lista.getInicio();
        int pos = 0;
        while (actual != null) {
            if (actual.dato.getId().equals(id)) {
                return pos;
            }
            actual = actual.siguiente;
            pos++;
        }
        return -1;
    }

    // Copia la lista a un arreglo (para ordenar y buscar)
    private Producto[] aArreglo() {
        Producto[] arr = new Producto[lista.getTamano()];
        Nodo<Producto> actual = lista.getInicio();
        int i = 0;
        while (actual != null) {
            arr[i] = actual.dato;
            actual = actual.siguiente;
            i++;
        }
        return arr;
    }

    // Ordena una COPIA por SKU (la lista original conserva el orden de llegada)
    public Producto[] listarOrdenado() {
        Producto[] arr = aArreglo();
        OrdenamientoBurbuja.ordenarPorSku(arr, arr.length);
        return arr;
    }

    // La búsqueda binaria necesita el arreglo ordenado con el mismo criterio que la
    // burbuja
    public Producto buscarPorSku(String sku) {
        Producto[] arr = listarOrdenado();
        int pos = BusquedaBinaria.buscar(arr, sku);
        if (pos == -1) {
            return null;
        }
        return arr[pos];
    }

    // Apila todos los productos; el último agregado queda arriba y de ahí se sacan
    public Producto[] recientes(int cantidad) {
        Pila<Producto> pila = new Pila<>();
        Nodo<Producto> actual = lista.getInicio();
        while (actual != null) {
            pila.apilar(actual.dato);
            actual = actual.siguiente;
        }

        // Si hay menos productos que los pedidos, se sacan solo los que hay
        int n = cantidad;
        if (lista.getTamano() < cantidad) {
            n = lista.getTamano();
        }

        Producto[] resultado = new Producto[n];
        for (int i = 0; i < n; i++) {
            resultado[i] = pila.desapilar();
        }
        return resultado;
    }

    public int total() {
        return lista.getTamano();
    }

    public double valorTotal() {
        return Recursividad.valorTotal(lista.getInicio());
    }
}