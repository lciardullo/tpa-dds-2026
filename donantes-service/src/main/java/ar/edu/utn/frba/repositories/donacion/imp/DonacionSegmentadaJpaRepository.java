package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface DonacionSegmentadaJpaRepository extends JpaRepository<DonacionSegmentada, Long> {
    void deleteByDonacion_Id(Long donacionId);

    List<DonacionSegmentada> findByDonacion_Id(Long donacionId);
}
