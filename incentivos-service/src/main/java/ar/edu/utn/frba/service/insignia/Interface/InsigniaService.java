package ar.edu.utn.frba.service.insignia.Interface;

import ar.edu.utn.frba.dto.response.InsigniaResponse;

import java.util.List;
import java.util.UUID;

public interface InsigniaService {

    List<InsigniaResponse>
    findByDonanteId(UUID donanteId);

}
