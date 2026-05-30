package ar.edu.utn.frba.service.insignia.Interface;

import ar.edu.utn.frba.dto.response.InsigniaResponse;

import java.util.List;

public interface InsigniaService {

    List<InsigniaResponse>
    findByDonanteId(Long donanteId);

}