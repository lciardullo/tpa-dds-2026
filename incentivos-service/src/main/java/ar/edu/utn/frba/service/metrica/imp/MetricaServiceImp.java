package ar.edu.utn.frba.service.metrica.imp;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.dto.response.MetricasResponse;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.service.metrica.MetricaService;
import org.springframework.stereotype.Service;

@Service
public class MetricaServiceImp
        implements MetricaService {

    private final DonanteRepository repository;

    public MetricaServiceImp(
            DonanteRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public MetricasResponse
    findMetricasByDonanteId(Long donanteId) {

        Donante perfil =
                repository.findById(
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
