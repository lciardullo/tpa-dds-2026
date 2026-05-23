package ar.edu.utn.frba.service.mision;

import ar.edu.utn.frba.dto.response.MisionResponse;

import java.util.List;

public interface MisionService {

    List<MisionResponse> findMisionesByDonanteId(Long donanteId);
    MisionResponse completarMisionDeUnDonante(Long donanteId, Long misionId);
}