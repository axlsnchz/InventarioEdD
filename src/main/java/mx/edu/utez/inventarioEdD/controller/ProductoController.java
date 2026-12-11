package mx.edu.utez.inventarioEdD.controller;

import jakarta.servlet.http.HttpSession;
import mx.edu.utez.inventarioEdD.model.Producto;
import mx.edu.utez.inventarioEdD.model.Usuario;
import mx.edu.utez.inventarioEdD.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProductoController {

    private final ProductoService service;
    private final Validator validador;

    public ProductoController(ProductoService service, Validator validador) {
        this.service = service;
        this.validador = validador;
    }

    private Long usuarioId(HttpSession sesion) {
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        return usuario.getId();
    }

    private void limpiarTextos(Producto producto) {
        if (producto.getCodigoSku() != null)
            producto.setCodigoSku(producto.getCodigoSku().trim());
        if (producto.getNombre() != null)
            producto.setNombre(producto.getNombre().trim());
        if (producto.getCategoria() != null)
            producto.setCategoria(producto.getCategoria().trim());
    }

    @GetMapping("/")
    public String inicio(HttpSession sesion, Model m) {
        Long uid = usuarioId(sesion);
        int total = service.total(uid);
        double valor = service.valorTotal(uid);
        Producto[] recientes = service.recientes(uid);

        m.addAttribute("totalProductos", total);
        m.addAttribute("valorTotal", valor);
        m.addAttribute("recientes", recientes);
        m.addAttribute("stockBajo", service.totalStockBajo(uid));
        m.addAttribute("agotados", service.totalAgotados(uid));

        return "index";
    }

    @GetMapping("/productos")
    public String listar(@RequestParam(required = false) String sku, HttpSession sesion, Model m) {
        Long uid = usuarioId(sesion);
        Producto[] productos;

        if (sku == null || sku.isBlank()) {
            productos = service.listar(uid);
        } else {
            Producto encontrado = service.buscarPorSku(uid, sku.trim());
            if (encontrado == null) {
                productos = new Producto[0];
            } else {
                productos = new Producto[] { encontrado };
            }
        }

        m.addAttribute("productos", productos);
        m.addAttribute("total", productos.length);
        m.addAttribute("sku", sku);
        return "productos";
    }

    @GetMapping("/productos/nuevo")
    public String nuevo(Model m) {
        m.addAttribute("producto", new Producto());
        return "formulario";
    }

    @PostMapping("/productos")
    public String guardar(@ModelAttribute("producto") Producto producto, BindingResult br, HttpSession sesion,
            RedirectAttributes ra) {
        Long uid = usuarioId(sesion);
        limpiarTextos(producto);
        validador.validate(producto, br);
        if (service.skuRepetido(uid, producto.getCodigoSku(), null)) {
            br.rejectValue("codigoSku", "dup", "Escribe un código que no esté repetido.");
        }
        if (br.hasErrors())
            return "formulario";

        service.registrar(uid, producto);
        ra.addFlashAttribute("mensaje", "Producto guardado correctamente");
        return "redirect:/productos";
    }

    @GetMapping("/productos/{id}")
    public String detalle(@PathVariable Long id, HttpSession sesion, Model m) {
        Producto p = service.buscarPorId(usuarioId(sesion), id);
        if (p == null)
            return "redirect:/productos";
        m.addAttribute("p", p);
        return "detalle";
    }

    @GetMapping("/productos/{id}/editar")
    public String editarForm(@PathVariable Long id, HttpSession sesion, Model m) {
        Producto p = service.buscarPorId(usuarioId(sesion), id);
        if (p == null)
            return "redirect:/productos";
        m.addAttribute("producto", p);
        return "formulario";
    }

    @PostMapping("/productos/{id}/editar")
    public String editar(@PathVariable Long id, @ModelAttribute("producto") Producto producto, BindingResult br,
            HttpSession sesion, RedirectAttributes ra) {
        Long uid = usuarioId(sesion);
        if (service.buscarPorId(uid, id) == null) {
            return "redirect:/productos";
        }
        limpiarTextos(producto);
        validador.validate(producto, br);
        producto.setId(id);
        if (service.skuRepetido(uid, producto.getCodigoSku(), id)) {
            br.rejectValue("codigoSku", "dup", "Escribe un código que no esté repetido.");
        }
        if (br.hasErrors())
            return "formulario";

        if (service.editar(uid, id, producto)) {
            ra.addFlashAttribute("mensaje", "Producto actualizado correctamente");
        }
        return "redirect:/productos";
    }

    @PostMapping("/productos/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession sesion, RedirectAttributes ra) {
        if (service.eliminar(usuarioId(sesion), id)) {
            ra.addFlashAttribute("mensaje", "Producto eliminado correctamente");
        }
        return "redirect:/productos";
    }
}
