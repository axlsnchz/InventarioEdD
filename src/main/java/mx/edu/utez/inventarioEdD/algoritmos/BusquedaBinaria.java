package mx.edu.utez.inventarioEdD.algoritmos;

import mx.edu.utez.inventarioEdD.model.Producto;

public class BusquedaBinaria {

    public static int buscar(Producto[] ordenado, String sku) {
        int inicio = 0;
        int fin = ordenado.length - 1;

        while (inicio <= fin) {
            int medio = (inicio + fin) / 2;
            int comparacion = sku.compareToIgnoreCase(ordenado[medio].getCodigoSku());

            if (comparacion == 0) {
                return medio;
            } else if (comparacion < 0) {
                fin = medio - 1;
            } else {
                inicio = medio + 1;
            }
        }

        return -1;
    }
}