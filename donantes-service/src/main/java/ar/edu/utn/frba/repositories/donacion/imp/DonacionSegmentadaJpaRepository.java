package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import org.springframework.data.jpa.repository.JpaRepository;

interface DonacionSegmentadaJpaRepository extends JpaRepository<DonacionSegmentada, Long> {
    void deleteByDonacion_Id(Long donacionId);
}
