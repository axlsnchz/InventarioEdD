package mx.edu.utez.inventarioEdD.controller;

import jakarta.servlet.http.HttpSession;
import mx.edu.utez.inventarioEdD.model.Movimiento;
import mx.edu.utez.inventarioEdD.model.Producto;
import mx.edu.utez.inventarioEdD.model.Usuario;
import mx.edu.utez.inventarioEdD.repository.MovimientoRepository;
import mx.edu.utez.inventarioEdD.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MovimientoController {

    private final ProductoService productoService;
    private final MovimientoRepository movimientoRepo;
    private final Validator validador;

    public MovimientoController(ProductoService productoService, MovimientoRepository movimientoRepo,
            Validator validador) {
        this.productoService = productoService;
        this.movimientoRepo = movimientoRepo;
        this.validador = validador;
    }

    private Long usuarioId(HttpSession sesion) {
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        return usuario.getId();
    }

    private void cargarDatosVista(Long uid, String tipo, Model m) {
        Producto[] productos = productoService.listar(uid);
        List<Long> ids = new ArrayList<>();
        Map<Long, String> nombres = new HashMap<>();
        for (Producto p : productos) {
            ids.add(p.getId());
            nombres.put(p.getId(), p.getNombre());
        }

        List<Movimiento> movimientos = ids.isEmpty()
                ? List.of()
                : movimientoRepo.findTop20ByProductoIdInAndTipoOrderByFechaHoraDesc(ids, tipo);

        m.addAttribute("productos", productos);
        m.addAttribute("movimientos", movimientos);
        m.addAttribute("nombres", nombres);
    }

    @GetMapping("/entradas")
    public String entradas(HttpSession sesion, Model m) {
        Long uid = usuarioId(sesion);
        m.addAttribute("movimiento", new Movimiento());
        cargarDatosVista(uid, "ENTRADA", m);
        return "entradas";
    }

    @PostMapping("/entradas")
    public String registrarEntrada(@ModelAttribute("movimiento") Movimiento movimiento, BindingResult br,
            HttpSession sesion, Model m, RedirectAttributes ra) {
        Long uid = usuarioId(sesion);
        validador.validate(movimiento, br);

        Producto producto = null;
        if (!br.hasFieldErrors("productoId")) {
            producto = productoService.buscarPorId(uid, movimiento.getProductoId());
            if (producto == null) {
                br.rejectValue("productoId", "invalido", "Selecciona un producto válido");
            }
        }

        if (producto != null && !br.hasFieldErrors("cantidad")) {
            int stockActual = producto.getStockActual() != null ? producto.getStockActual() : 0;
            int disponible = 100000 - stockActual;
            if (disponible <= 0) {
                br.rejectValue("cantidad", "limite", "Este producto ya alcanzó el stock máximo de 100000");
            } else if (movimiento.getCantidad() > disponible) {
                br.rejectValue("cantidad", "limite",
                        "El stock no puede pasar de 100000 (puedes agregar máximo " + disponible + ")");
            }
        }

        if (br.hasErrors()) {
            cargarDatosVista(uid, "ENTRADA", m);
            return "entradas";
        }

        int stockActual = producto.getStockActual() != null ? producto.getStockActual() : 0;
        movimiento.setTipo("ENTRADA");
        movimientoRepo.save(movimiento);
        productoService.actualizarStock(uid, producto.getId(), stockActual + movimiento.getCantidad());
        ra.addFlashAttribute("mensaje", "Entrada registrada correctamente");
        return "redirect:/entradas";
    }

    @GetMapping("/salidas")
    public String salidas(HttpSession sesion, Model m) {
        Long uid = usuarioId(sesion);
        m.addAttribute("movimiento", new Movimiento());
        cargarDatosVista(uid, "SALIDA", m);
        return "salidas";
    }

    @PostMapping("/salidas")
    public String registrarSalida(@ModelAttribute("movimiento") Movimiento movimiento, BindingResult br,
            HttpSession sesion, Model m, RedirectAttributes ra) {
        Long uid = usuarioId(sesion);
        validador.validate(movimiento, br);

        Producto producto = null;
        if (!br.hasFieldErrors("productoId")) {
            producto = productoService.buscarPorId(uid, movimiento.getProductoId());
            if (producto == null) {
                br.rejectValue("productoId", "invalido", "Selecciona un producto válido");
            }
        }

        if (producto != null && !br.hasFieldErrors("cantidad")) {
            int stockActual = producto.getStockActual() != null ? producto.getStockActual() : 0;
            if (movimiento.getCantidad() > stockActual) {
                br.rejectValue("cantidad", "stock",
                        "La cantidad no puede ser mayor al stock actual (" + stockActual + ")");
            }
        }

        if (br.hasErrors()) {
            cargarDatosVista(uid, "SALIDA", m);
            return "salidas";
        }

        int stockActual = producto.getStockActual() != null ? producto.getStockActual() : 0;
        movimiento.setTipo("SALIDA");
        movimientoRepo.save(movimiento);
        productoService.actualizarStock(uid, producto.getId(), stockActual - movimiento.getCantidad());
        ra.addFlashAttribute("mensaje", "Salida registrada correctamente");
        return "redirect:/salidas";
    }
}
