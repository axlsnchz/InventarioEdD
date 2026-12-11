package mx.edu.utez.inventarioEdD.repository;

import mx.edu.utez.inventarioEdD.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    boolean existsByCodigoSku(String codigoSku);

    List<Producto> findAllByOrderByIdAsc();

    List<Producto> findByUsuarioId(Long usuarioId);
}