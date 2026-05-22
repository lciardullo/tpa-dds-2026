package ar.edu.utn.frba.service.insignia.imp;

import ar.edu.utn.frba.domain.PerfilIncentivosDonante;
import ar.edu.utn.frba.domain.insignia.InsigniaObtenida;
import ar.edu.utn.frba.dto.response.InsigniaResponse;
import ar.edu.utn.frba.repository.PerfilIncentivosRepository;
import ar.edu.utn.frba.service.insignia.Interface.InsigniaService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class InsigniaServiceImp
        implements InsigniaService {

    private final PerfilIncentivosRepository repository;

    public InsigniaServiceImp(
            PerfilIncentivosRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public List<InsigniaResponse>
    findByDonanteId(Long donanteId) {

        PerfilIncentivosDonante perfil =
                repository.buscarPorDonanteId(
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
        }

        return responses;
    }
}