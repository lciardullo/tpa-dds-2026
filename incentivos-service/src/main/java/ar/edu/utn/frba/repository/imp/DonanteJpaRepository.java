package ar.edu.utn.frba.repository.imp;

import java.util.List;
import java.time.LocalDateTime;

import ar.edu.utn.frba.domain.Donante;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface DonanteJpaRepository extends JpaRepository<Donante, Long> {
  Optional<Donante> findByDonanteId(UUID donanteId);
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select d from Donante d where d.donanteId = :id")
  Optional<Donante> buscarParaActualizar(@Param("id") UUID donanteId);

  @Query("select new ar.edu.utn.frba.dto.response.DonacionesMensualesResponse(year(d.fechaDonacion), month(d.fechaDonacion), count(d)) "
          + "from DonacionProcesada d where d.donanteId = :id and d.estado = ar.edu.utn.frba.domain.enumeracion.EstadoDonacion.RECIBIDA_EXITOSAMENTE "
          + "and d.fechaDonacion >= :desde and d.fechaDonacion < :hasta group by year(d.fechaDonacion), month(d.fechaDonacion)")
  List<ar.edu.utn.frba.dto.response.DonacionesMensualesResponse> historialMensual(UUID id,
          LocalDateTime desde, LocalDateTime hasta);
}
