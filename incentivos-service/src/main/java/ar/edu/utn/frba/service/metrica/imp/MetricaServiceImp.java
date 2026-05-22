package ar.edu.utn.frba.service.metrica.imp;

import ar.edu.utn.frba.domain.PerfilIncentivosDonante;
import ar.edu.utn.frba.dto.response.MetricasResponse;
import ar.edu.utn.frba.repository.PerfilIncentivosRepository;
import ar.edu.utn.frba.service.metrica.MetricaService;
import org.springframework.stereotype.Service;

@Service
public class MetricaServiceImp
        implements MetricaService {

    private final PerfilIncentivosRepository repository;

    public MetricaServiceImp(
            PerfilIncentivosRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public MetricasResponse
    findMetricasByDonanteId(Long donanteId) {

        PerfilIncentivosDonante perfil =
                repository.buscarPorDonanteId(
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
                perfil.getCategoriaActual().name();

        response.impactoAcumulado =
                perfil.getImpactoAcumulado().toString();

        return response;
    }
}