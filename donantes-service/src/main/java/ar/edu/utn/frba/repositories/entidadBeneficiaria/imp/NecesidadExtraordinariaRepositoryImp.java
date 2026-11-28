package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadExtraoridinariaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class NecesidadExtraordinariaRepositoryImp implements NecesidadExtraoridinariaRepository {
    private final NecesidadJpaRepository necesidadJpaRepository;

    public NecesidadExtraordinariaRepositoryImp(NecesidadJpaRepository necesidadJpaRepository) {
        this.necesidadJpaRepository = necesidadJpaRepository;
    }

    @Override
    public List<Necesidad> findAll() {
        return necesidadJpaRepository.findByTipoNecesidadAndFechaBajaIsNull("EXTRAORDINARIA");
    }

    @Override
    public Optional<Necesidad> findById(Long id) {
        return necesidadJpaRepository.buscarParaActualizar(id)
                .filter(n -> n.estaActiva() && n.getTipoNecesidad() == TipoNecesidad.EXTRAORDINARIA);
    }

    @Override
    public Necesidad save(Necesidad necesidadExtraordinaria) {
        return necesidadJpaRepository.save(necesidadExtraordinaria);
    }

    @Override
    public void delete(Necesidad necesidadExtraordinaria) {
        necesidadJpaRepository.delete(necesidadExtraordinaria);
    }
}
