package ar.edu.utn.frba.service.metrica.imp;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.dto.response.MetricasResponse;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.service.metrica.MetricaService;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class MetricaServiceImp
        implements MetricaService {

    private final DonanteJpaRepository repository;

    public MetricaServiceImp(
            DonanteJpaRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public MetricasResponse
    findMetricasByDonanteId(UUID donanteId) {

        Donante perfil =
                repository.findByDonanteId(
                        donanteId
                ).orElse(null);

        if (perfil == null) {
            return null;
        }

        MetricasResponse response =
                new MetricasResponse();

        response.donanteId =
                perfil.getDonanteId();

        response.totalDonaciones =
                perfil.getTotalDonacionesHistoricas();

        response.totalMisionesCompletadas =
                perfil.getTotalMisionesCumplidas();

        response.totalOrganizacionesAyudadas =
                perfil.getTotalOrganizacionesAyudadas();

        response.categoriaActual =
                perfil.getCategoriaActual() != null ? perfil.getCategoriaActual().name() : null;

        response.impactoAcumulado =
                perfil.getImpactoAcumulado() != null ? perfil.getImpactoAcumulado().toString() : null;

        return response;
    }
}
