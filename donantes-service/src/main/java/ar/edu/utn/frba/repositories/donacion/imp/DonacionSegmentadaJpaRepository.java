package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface DonacionSegmentadaJpaRepository extends JpaRepository<DonacionSegmentada, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select d from DonacionSegmentada d where d.id = :id")
    java.util.Optional<DonacionSegmentada> findParaActualizar(Long id);
    void deleteByDonacion_Id(Long donacionId);

    List<DonacionSegmentada> findByDonacion_Id(Long donacionId);
}
