package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.Necesidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface NecesidadJpaRepository extends JpaRepository<Necesidad, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from Necesidad n where n.id = :id")
    Optional<Necesidad> buscarParaActualizar(Long id);

    @EntityGraph(attributePaths = {"subCategoria", "subCategoria.categoria"})
    List<Necesidad> findByTipoNecesidadAndFechaBajaIsNull(String tipoNecesidad);

    @Query("select n.id from Necesidad n where n.tipoNecesidad = 'RECURRENTE' and n.fechaBaja is null "
            + "and (n.proximaRenovacion is null or n.proximaRenovacion <= :hoy) order by n.id")
    List<Long> buscarVencidas(LocalDate hoy, Pageable pagina);
}
