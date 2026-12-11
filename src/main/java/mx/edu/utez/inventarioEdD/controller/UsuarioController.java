package mx.edu.utez.inventarioEdD.controller;

import jakarta.servlet.http.HttpSession;
import mx.edu.utez.inventarioEdD.model.Usuario;
import mx.edu.utez.inventarioEdD.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioController {

    private final UsuarioService service;
    private final Validator validador;

    public UsuarioController(UsuarioService service, Validator validador) {
        this.service = service;
        this.validador = validador;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String iniciarSesion(@RequestParam String email, @RequestParam String password, HttpSession sesion,
            Model m) {
        Usuario usuario = service.iniciarSesion(email.trim().toLowerCase(), password);
        if (usuario == null) {
            m.addAttribute("email", email);
            m.addAttribute("error", "Correo o contraseña incorrectos");
            return "login";
        }
        sesion.setAttribute("usuario", usuario);
        if ("ADMIN".equals(usuario.getRol())) {
            return "redirect:/admin/cuentas";
        }
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/registro")
    public String registroForm(Model m) {
        m.addAttribute("usuario", new Usuario());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@ModelAttribute("usuario") Usuario usuario, BindingResult br, RedirectAttributes ra) {
        if (usuario.getNombreCompleto() != null)
            usuario.setNombreCompleto(usuario.getNombreCompleto().trim());
        if (usuario.getEmail() != null)
            usuario.setEmail(usuario.getEmail().trim().toLowerCase());
        usuario.setRol("DUENO");
        validador.validate(usuario, br);
        if (!br.hasFieldErrors("email") && service.emailRepetido(usuario.getEmail())) {
            br.rejectValue("email", "dup", "Ese correo ya está registrado");
        }
        if (usuario.getConfirmarPassword() == null || !usuario.getConfirmarPassword().equals(usuario.getPassword())) {
            br.rejectValue("confirmarPassword", "noCoincide", "Las contraseñas no coinciden");
        }
        if (br.hasErrors())
            return "registro";

        service.registrar(usuario);
        ra.addFlashAttribute("mensaje", "Cuenta creada, ya puedes iniciar sesión");
        return "redirect:/login";
    }
}
