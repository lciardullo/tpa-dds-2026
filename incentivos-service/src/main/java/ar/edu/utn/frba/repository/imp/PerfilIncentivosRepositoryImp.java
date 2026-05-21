package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.PerfilIncentivosDonante;
import ar.edu.utn.frba.repository.PerfilIncentivosRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class PerfilIncentivosRepositoryImp
        implements PerfilIncentivosRepository {

    private final Map<Long, PerfilIncentivosDonante>
            perfiles = new HashMap<>();

    @Override
    public Optional<PerfilIncentivosDonante>
    buscarPorDonanteId(Long donanteId) {

        return Optional.ofNullable(
                perfiles.get(donanteId)
        );
    }

    @Override
    public void guardar(
            PerfilIncentivosDonante perfil
    ) {

        perfiles.put(
                perfil.getDonanteId(),
                perfil
        );
    }
}