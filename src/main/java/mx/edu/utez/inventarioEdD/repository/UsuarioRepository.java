package mx.edu.utez.inventarioEdD.repository;

import mx.edu.utez.inventarioEdD.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByEmail(String email);

    boolean existsByRol(String rol);

    Usuario findByEmail(String email);
}
