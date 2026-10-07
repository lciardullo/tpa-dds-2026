package ar.edu.utn.frba.frontend.dto;

import java.util.List;

// Body de POST /api/v1/donantes/personas-juridicas (donantes-service).
public record DonantePersonaJuridicaCreateDTO(
        String razonSocial,
        String tipo,
        Long rubroId,
        List<RepresentanteDTO> representantes,
        DireccionDTO direccion,
        MedioContactoDTO email) {
}
