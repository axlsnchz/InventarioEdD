package mx.edu.utez.inventarioEdD.controller;

import mx.edu.utez.inventarioEdD.model.Usuario;
import mx.edu.utez.inventarioEdD.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AdminController {

    private final UsuarioService service;

    public AdminController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/admin/cuentas")
    public String cuentas(Model m) {
        List<Usuario> cuentas = service.listar();
        m.addAttribute("cuentas", cuentas);
        m.addAttribute("total", cuentas.size());
        return "cuentas";
    }
}
