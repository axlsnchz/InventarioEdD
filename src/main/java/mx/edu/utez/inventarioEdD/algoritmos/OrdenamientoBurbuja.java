package mx.edu.utez.inventarioEdD.algoritmos;

import mx.edu.utez.inventarioEdD.model.Producto;

public class OrdenamientoBurbuja {

    public static void ordenarPorSku(Producto[] arreglo, int total) {
        for (int i = 0; i < total - 1; i++) {
            for (int j = 0; j < total - 1 - i; j++) {
                if (arreglo[j].getCodigoSku().compareToIgnoreCase(arreglo[j + 1].getCodigoSku()) > 0) {
                    Producto temp = arreglo[j];
                    arreglo[j] = arreglo[j + 1];
                    arreglo[j + 1] = temp;
                }
            }
        }
    }
}