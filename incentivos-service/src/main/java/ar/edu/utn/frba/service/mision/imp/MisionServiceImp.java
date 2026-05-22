package ar.edu.utn.frba.service.mision.imp;

import ar.edu.utn.frba.domain.PerfilIncentivosDonante;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import ar.edu.utn.frba.dto.response.MisionResponse;
import ar.edu.utn.frba.repository.PerfilIncentivosRepository;
import ar.edu.utn.frba.service.mision.MisionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MisionServiceImp
        implements MisionService {

    private final PerfilIncentivosRepository repository;

    public MisionServiceImp(
            PerfilIncentivosRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public List<MisionResponse>
    findMisionesByDonanteId(Long donanteId) {

        PerfilIncentivosDonante perfil =
                repository.buscarPorDonanteId(
                        donanteId
                ).orElse(null);

        if (perfil == null
                || perfil.getProgresosMisiones() == null) {

            return List.of();
        }

        List<MisionResponse> responses =
                new ArrayList<>();

        for (ProgresoMision progreso
                : perfil.getProgresosMisiones()) {

            MisionResponse response =
                    new MisionResponse();

            response.id =
                    progreso.getMision().getId();

            response.nombre =
                    progreso.getMision().getNombre();

            response.descripcion =
                    progreso.getMision().getDescripcion();

            response.progresoActual =
                    progreso.getValorActual();

            response.objetivo =
                    progreso.getObjetivo();

            response.estado =
                    progreso.getEstado().name();

            responses.add(response);
        }

        return responses;
    }
}