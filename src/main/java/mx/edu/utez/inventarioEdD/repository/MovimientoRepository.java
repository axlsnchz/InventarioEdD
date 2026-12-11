package mx.edu.utez.inventarioEdD.repository;

import mx.edu.utez.inventarioEdD.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findTop20ByProductoIdInAndTipoOrderByFechaHoraDesc(List<Long> productoIds, String tipo);

    @Transactional
    void deleteByProductoId(Long productoId);
}
