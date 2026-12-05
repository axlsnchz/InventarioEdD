package mx.edu.utez.inventarioEdD.service;

import jakarta.annotation.PostConstruct;
import mx.edu.utez.inventarioEdD.estructuras.Cola;
import mx.edu.utez.inventarioEdD.model.Producto;
import mx.edu.utez.inventarioEdD.repository.ProductoRepository;
import mx.edu.utez.inventarioEdD.tad.Inventario;
import org.springframework.stereotype.Service;

@Service
public class ProductoService {

    private final ProductoRepository repo;
    private final Inventario inventario = new Inventario();
    private final Cola<Producto> colaRegistro = new Cola<>();   // cola de registro (FIFO)

    public ProductoService(ProductoRepository repo) {
        this.repo = repo;
    }

    @PostConstruct
    public void cargarInventario() {
        inventario.cargar(repo.findAllByOrderByIdAsc());
    }

    public void registrar(Producto p) {
        colaRegistro.encolar(p);
        procesarCola();
    }

    private void procesarCola() {
        while (!colaRegistro.isEmpty()) {
            Producto p = colaRegistro.peek();
            Producto guardado = repo.save(p);
            inventario.agregar(guardado);
            colaRegistro.desencolar();
        }
    }

    public boolean editar(Long id, Producto datos) {
        Producto original = inventario.buscarPorId(id);
        if (original == null) {
            return false;
        }

        original.setCodigoSku(datos.getCodigoSku());
        original.setNombre(datos.getNombre());
        original.setCategoria(datos.getCategoria());
        original.setDescripcion(datos.getDescripcion());
        original.setPrecio(datos.getPrecio());
        original.setImagenUrl(datos.getImagenUrl());
        original.setStockActual(datos.getStockActual());
        original.setStockMinimo(datos.getStockMinimo());

        Producto guardado = repo.save(original);
        return inventario.actualizar(guardado);
    }

    public boolean eliminar(Long id) {
        if (inventario.buscarPorId(id) == null) {
            return false;
        }

        repo.deleteById(id);
        return inventario.eliminar(id);
    }

    public Producto[] listar() {
        return inventario.listarOrdenado();
    }

    public Producto buscarPorId(Long id) {
        return inventario.buscarPorId(id);
    }

    public Producto buscarPorSku(String sku) {
        return inventario.buscarPorSku(sku);
    }

    public boolean skuRepetido(String sku, Long idActual) {
        if (sku == null || sku.isBlank()) {
            return false;
        }

        Producto encontrado = inventario.buscarPorSku(sku);
        if (encontrado == null) {
            return false;
        }

        if (idActual == null) {
            return true;
        }

        return !encontrado.getId().equals(idActual);
    }

    public Producto[] recientes() {
        return inventario.recientes(5);
    }

    public int total() {
        return inventario.total();
    }

    public double valorTotal() {
        return inventario.valorTotal();
    }
}