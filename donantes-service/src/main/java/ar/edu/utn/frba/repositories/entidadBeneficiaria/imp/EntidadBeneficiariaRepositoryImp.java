package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class EntidadBeneficiariaRepositoryImp implements EntidadBeneficiariaRepository {
    private final List<EntidadBeneficiaria> entidadBeneficiarias = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public List<EntidadBeneficiaria> findAll() {
        return new ArrayList<>(entidadBeneficiarias);
    }

    @Override
    public Optional<EntidadBeneficiaria> findById(Long id) {
        return entidadBeneficiarias.stream().filter(entidad -> entidad.getId().equals(id)).findFirst();
    }

    @Override
    public EntidadBeneficiaria save(EntidadBeneficiaria entidadBeneficiaria) {
        if (entidadBeneficiaria.getId() == null) {
            entidadBeneficiaria.setId(generadorId.siguiente());
            entidadBeneficiarias.add(entidadBeneficiaria);
            return entidadBeneficiaria;
        }
        delete(entidadBeneficiaria);
        entidadBeneficiarias.add(entidadBeneficiaria);
        return entidadBeneficiaria;
    }

    @Override
    public void delete(EntidadBeneficiaria entidadBeneficiaria) {
        if (entidadBeneficiaria.getId() == null) {
            return;
        }
        entidadBeneficiarias.removeIf(entidad -> entidad.getId().equals(entidadBeneficiaria.getId()));
    }
}
