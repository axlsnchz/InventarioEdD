package mx.edu.utez.inventarioEdD.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.inventarioEdD.model.Usuario;
import org.springframework.web.servlet.HandlerInterceptor;

public class SesionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession sesion = request.getSession(false);
        Usuario usuario = sesion != null ? (Usuario) sesion.getAttribute("usuario") : null;

        if (usuario == null) {
            response.sendRedirect("/login");
            return false;
        }

        String ruta = request.getRequestURI();
        String rol = usuario.getRol();

        if (ruta.startsWith("/admin") && !"ADMIN".equals(rol)) {
            response.sendRedirect("/");
            return false;
        }

        if ((ruta.equals("/") || ruta.startsWith("/productos") || ruta.startsWith("/entradas")
                || ruta.startsWith("/salidas"))
                && !"DUENO".equals(rol)) {
            response.sendRedirect("/admin/cuentas");
            return false;
        }

        return true;
    }
}
