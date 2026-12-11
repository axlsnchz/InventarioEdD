package mx.edu.utez.inventarioEdD.service;

import mx.edu.utez.inventarioEdD.estructuras.Cola;
import mx.edu.utez.inventarioEdD.model.Producto;
import mx.edu.utez.inventarioEdD.repository.MovimientoRepository;
import mx.edu.utez.inventarioEdD.repository.ProductoRepository;
import mx.edu.utez.inventarioEdD.tad.Inventario;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ProductoService {

    private final ProductoRepository repo;
    private final MovimientoRepository movimientoRepo;
    private final Map<Long, Inventario> inventarios = new HashMap<>();
    private final Cola<Producto> colaRegistro = new Cola<>();

    public ProductoService(ProductoRepository repo, MovimientoRepository movimientoRepo) {
        this.repo = repo;
        this.movimientoRepo = movimientoRepo;
    }

    private Inventario inventarioDe(Long usuarioId) {
        Inventario inventario = inventarios.get(usuarioId);
        if (inventario == null) {
            inventario = new Inventario();
            inventario.cargar(repo.findByUsuarioId(usuarioId));
            inventarios.put(usuarioId, inventario);
        }
        return inventario;
    }

    public void registrar(Long usuarioId, Producto p) {
        p.setUsuarioId(usuarioId);
        colaRegistro.encolar(p);
        procesarCola();
    }

    private void procesarCola() {
        while (!colaRegistro.isEmpty()) {
            Producto p = colaRegistro.peek();
            Producto guardado = repo.save(p);
            inventarioDe(guardado.getUsuarioId()).agregar(guardado);
            colaRegistro.desencolar();
        }
    }

    public boolean editar(Long usuarioId, Long id, Producto datos) {
        Inventario inventario = inventarioDe(usuarioId);
        Producto original = inventario.buscarPorId(id);
        if (original == null) {
            return false;
        }

        original.setCodigoSku(datos.getCodigoSku());
        original.setNombre(datos.getNombre());
        original.setCategoria(datos.getCategoria());
        original.setDescripcion(datos.getDescripcion());
        original.setPrecio(datos.getPrecio());
        original.setStockMinimo(datos.getStockMinimo());

        Producto guardado = repo.save(original);
        return inventario.actualizar(guardado);
    }

    public boolean actualizarStock(Long usuarioId, Long productoId, int nuevoStock) {
        Inventario inventario = inventarioDe(usuarioId);
        Producto original = inventario.buscarPorId(productoId);
        if (original == null) {
            return false;
        }

        original.setStockActual(nuevoStock);
        Producto guardado = repo.save(original);
        return inventario.actualizar(guardado);
    }

    public boolean eliminar(Long usuarioId, Long id) {
        Inventario inventario = inventarioDe(usuarioId);
        if (inventario.buscarPorId(id) == null) {
            return false;
        }

        movimientoRepo.deleteByProductoId(id);
        repo.deleteById(id);
        return inventario.eliminar(id);
    }

    public Producto[] listar(Long usuarioId) {
        return inventarioDe(usuarioId).listarOrdenado();
    }

    public Producto buscarPorId(Long usuarioId, Long id) {
        return inventarioDe(usuarioId).buscarPorId(id);
    }

    public Producto buscarPorSku(Long usuarioId, String sku) {
        return inventarioDe(usuarioId).buscarPorSku(sku);
    }

    public boolean skuRepetido(Long usuarioId, String sku, Long idActual) {
        if (sku == null || sku.isBlank()) {
            return false;
        }

        Producto encontrado = inventarioDe(usuarioId).buscarPorSku(sku.trim());
        if (encontrado == null) {
            return false;
        }

        if (idActual == null) {
            return true;
        }

        return !encontrado.getId().equals(idActual);
    }

    public Producto[] recientes(Long usuarioId) {
        return inventarioDe(usuarioId).recientes(5);
    }

    public int total(Long usuarioId) {
        return inventarioDe(usuarioId).total();
    }

    public double valorTotal(Long usuarioId) {
        return inventarioDe(usuarioId).valorTotal();
    }

    public int totalStockBajo(Long usuarioId) {
        Producto[] productos = inventarioDe(usuarioId).listarOrdenado();
        int conteo = 0;
        for (Producto p : productos) {
            if (p.getStockActual() != null && p.getStockMinimo() != null && p.getStockActual() > 0
                    && p.getStockActual() <= p.getStockMinimo()) {
                conteo++;
            }
        }
        return conteo;
    }

    public int totalAgotados(Long usuarioId) {
        Producto[] productos = inventarioDe(usuarioId).listarOrdenado();
        int conteo = 0;
        for (Producto p : productos) {
            if (p.getStockActual() == null || p.getStockActual() == 0) {
                conteo++;
            }
        }
        return conteo;
    }
}
