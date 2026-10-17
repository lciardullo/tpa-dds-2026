package ar.edu.utn.frba.frontend.dto;

import java.util.List;
import java.util.UUID;

public record DonantePersonaJuridicaDTO(
        UUID id,
        String tipoDonante,
        String razonSocial,
        String tipo,
        RubroDTO rubro,
        List<RepresentanteDTO> representantes,
        MedioContactoDTO email,
        DireccionDTO direccion
) {
}
