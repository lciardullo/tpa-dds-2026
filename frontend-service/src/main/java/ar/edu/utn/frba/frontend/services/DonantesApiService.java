package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DonantePersonaDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaJuridicaDTO;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonantesApiService {

    private final WebApiCallerService apiCaller;
    private final String donantesServiceUrl;

    public DonantesApiService(
            WebApiCallerService apiCaller,
            @Value("${services.donantes.base-url}") String donantesServiceUrl) {
        this.apiCaller = apiCaller;
        this.donantesServiceUrl = donantesServiceUrl;
    }

    public List<DonantePersonaDTO> obtenerPersonas() {
        List<DonantePersonaDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/donantes/personas",
                DonantePersonaDTO.class
        );
        return response != null ? response : List.of();
    }

    public List<DonantePersonaJuridicaDTO> obtenerPersonasJuridicas() {
        List<DonantePersonaJuridicaDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/donantes/personas-juridicas",
                DonantePersonaJuridicaDTO.class
        );
        return response != null ? response : List.of();
    }
}
