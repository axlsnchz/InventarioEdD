package mx.edu.utez.inventarioEdD.controller;

import jakarta.validation.Valid;
import mx.edu.utez.inventarioEdD.model.Producto;
import mx.edu.utez.inventarioEdD.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String inicio(Model m) {
        // Obtenemos total, valor total (calculado por recursividad) y recientes (desde la pila)
        int total = service.total();
        double valor = service.valorTotal();
        Producto[] recientes = service.recientes();

        // Atributos requeridos por el contrato para index.html
        m.addAttribute("totalProductos", total);
        m.addAttribute("valorTotal", valor);
        m.addAttribute("recientes", recientes);

        return "index";
    }

    @GetMapping("/productos")
    public String listar(@RequestParam(required = false) String sku, Model m) {
        Producto[] productos;

        if (sku == null || sku.isBlank()) {
            productos = service.listar();
        } else {
            Producto encontrado = service.buscarPorSku(sku.trim());
            if (encontrado == null) {
                productos = new Producto[0];
            } else {
                productos = new Producto[]{encontrado};
            }
        }

        m.addAttribute("productos", productos);
        m.addAttribute("total", productos.length);
        return "productos";
    }

    @GetMapping("/productos/nuevo")
    public String nuevo(Model m) {
        m.addAttribute("producto", new Producto());
        return "formulario";
    }

    @PostMapping("/productos")
    public String guardar(@Valid @ModelAttribute("producto") Producto producto, BindingResult br) {
        if (service.skuRepetido(producto.getCodigoSku(), null)) {
            br.rejectValue("codigoSku", "dup", "Escribe un código que no esté repetido.");
        }
        if (br.hasErrors()) return "formulario";

        service.registrar(producto);   // entra a la cola → BD
        return "redirect:/productos";
    }

    @GetMapping("/productos/{id}")
    public String detalle(@PathVariable Long id, Model m) {
        Producto p = service.buscarPorId(id);
        if (p == null) return "redirect:/productos";
        m.addAttribute("p", p);
        return "detalle";
    }

    @GetMapping("/productos/{id}/editar")
    public String editarForm(@PathVariable Long id, Model m) {
        Producto p = service.buscarPorId(id);
        if (p == null) return "redirect:/productos";
        m.addAttribute("producto", p);
        return "formulario";
    }

    @PostMapping("/productos/{id}/editar")
    public String editar(@PathVariable Long id, @Valid @ModelAttribute("producto") Producto producto, BindingResult br) {
        producto.setId(id);   // el id viene de la ruta
        if (service.skuRepetido(producto.getCodigoSku(), id)) {
            br.rejectValue("codigoSku", "dup", "Escribe un código que no esté repetido.");
        }
        if (br.hasErrors()) return "formulario";

        service.editar(id, producto);
        return "redirect:/productos";
    }

    @PostMapping("/productos/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return "redirect:/productos";
    }



}