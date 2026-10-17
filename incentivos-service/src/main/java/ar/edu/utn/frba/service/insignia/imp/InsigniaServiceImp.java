package ar.edu.utn.frba.service.insignia.imp;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.insignia.InsigniaObtenida;
import ar.edu.utn.frba.dto.response.InsigniaResponse;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.service.insignia.Interface.InsigniaService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Service
public class InsigniaServiceImp
        implements InsigniaService {

    private final DonanteJpaRepository repository;

    public InsigniaServiceImp(
            DonanteJpaRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public List<InsigniaResponse>
    findByDonanteId(UUID donanteId) {

        Donante perfil =
                repository.findByDonanteId(
                        donanteId
                ).orElse(null);

        if (perfil == null
                || perfil.getInsigniasObtenidas() == null) {

            return List.of();
        }

        List<InsigniaResponse> responses =
                new ArrayList<>();

        for (InsigniaObtenida insigniaObtenida
                : perfil.getInsigniasObtenidas()) {

            InsigniaResponse response =
                    new InsigniaResponse();

            response.id =
                    insigniaObtenida
                            .getInsignia()
                            .getId();

            response.nombre =
                    insigniaObtenida
                            .getInsignia()
                            .getNombre();

            response.descripcion =
                    insigniaObtenida
                            .getInsignia()
                            .getDescripcion();

            responses.add(response);
            response.imagenBaseUrl = insigniaObtenida.getInsignia().getImagenBaseUrl();
        }

        return responses;
    }
}
