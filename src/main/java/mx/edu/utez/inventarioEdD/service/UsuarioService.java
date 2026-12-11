package mx.edu.utez.inventarioEdD.service;

import mx.edu.utez.inventarioEdD.model.Usuario;
import mx.edu.utez.inventarioEdD.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repositorio;
    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    public boolean emailRepetido(String email) {
        return repositorio.existsByEmail(email);
    }

    public boolean existeAdmin() {
        return repositorio.existsByRol("ADMIN");
    }

    public void registrar(Usuario usuario) {
        usuario.setPassword(cifrador.encode(usuario.getPassword()));
        repositorio.save(usuario);
    }

    public Usuario iniciarSesion(String email, String password) {
        Usuario usuario = repositorio.findByEmail(email);
        if (usuario == null)
            return null;
        if (!cifrador.matches(password, usuario.getPassword()))
            return null;
        return usuario;
    }

    public List<Usuario> listar() {
        return repositorio.findAll();
    }
}
