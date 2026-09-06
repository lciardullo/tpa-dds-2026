package ar.edu.utn.frba.service.mision;

import ar.edu.utn.frba.dto.response.MisionResponse;

import java.util.List;
import java.util.UUID;

public interface MisionService {

    List<MisionResponse> findMisionesByDonanteId(UUID donanteId);
    MisionResponse completarMisionDeUnDonante(UUID donanteId, Long misionId);
}
