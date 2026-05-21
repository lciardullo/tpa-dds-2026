package ar.edu.utn.frba.service.insignia.imp;

import ar.edu.utn.frba.dto.response.InsigniaResponse;
import ar.edu.utn.frba.service.insignia.Interface.InsigniaService;

import java.util.List;

public class InsigniaServiceImp
        implements InsigniaService {

    @Override
    public List<InsigniaResponse> findById(Long id) {

        InsigniaResponse response =
                new InsigniaResponse();

        response.id = 1L;
        response.nombre = "Primer Donacion";
        response.descripcion =
                "Otorgada por completar la primera mision";

        return List.of(response);
    }
}