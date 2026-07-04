package ar.edu.utn.frba.repositories.entrega.imp;

import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class EntregaRepositoryImp implements EntregaRepository {

    private final List<Entrega> entregas = new ArrayList<>();
    private final GeneradorIdSecuencial generadorIdEntrega = new GeneradorIdSecuencial();

    @Override
    public List<Entrega> findAll() {
        return new ArrayList<>(entregas);
    }

    @Override
    public Optional<Entrega> findById(Long id) {
        return entregas.stream().filter(entrega -> entrega.getId().equals(id)).findFirst();
    }

    @Override
    public Optional<Entrega> findByIdDonacion(String idDonacion) {
        return entregas.stream()
                .filter(entrega -> entrega.getIdDonacion() != null && entrega.getIdDonacion().equals(idDonacion))
                .findFirst();
    }

    @Override
    public Entrega save(Entrega entrega) {
        if (entrega.getId() == null) {
            entrega.setId(generadorIdEntrega.siguiente());
            entregas.add(entrega);
            return entrega;
        }
        delete(entrega);
        entregas.add(entrega);
        return entrega;
    }

    @Override
    public void delete(Entrega entrega) {
        if (entrega.getId() == null) {
            return;
        }
        entregas.removeIf(actual -> actual.getId().equals(entrega.getId()));
    }
}
