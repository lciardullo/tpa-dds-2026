package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadRecurrenteRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class NecesidadRecurrenteRepositoryImp implements NecesidadRecurrenteRepository {
    private final NecesidadJpaRepository necesidadJpaRepository;

    public NecesidadRecurrenteRepositoryImp(NecesidadJpaRepository necesidadJpaRepository) {
        this.necesidadJpaRepository = necesidadJpaRepository;
    }

    @Override
    public List<Necesidad> findAll() {
        return necesidadJpaRepository.findByTipoNecesidadAndFechaBajaIsNull("RECURRENTE");
    }

    @Override
    public Optional<Necesidad> findById(Long id) {
        return necesidadJpaRepository.buscarParaActualizar(id)
                .filter(n -> n.estaActiva() && n.getTipoNecesidad() == TipoNecesidad.RECURRENTE);
    }

    @Override
    public Necesidad save(Necesidad necesidadRecurrente) {
        return necesidadJpaRepository.save(necesidadRecurrente);
    }

    @Override
    public void delete(Necesidad necesidadRecurrente) {
        necesidadJpaRepository.delete(necesidadRecurrente);
    }
}
