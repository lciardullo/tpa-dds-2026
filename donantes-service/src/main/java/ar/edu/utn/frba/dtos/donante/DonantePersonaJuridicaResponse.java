package ar.edu.utn.frba.dtos.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoResponse;

import java.util.List;

public record DonantePersonaJuridicaResponse(
        String razonSocial,
        TipoAsociacion tipo,
        RubroResponse rubro,
        List<RepresentanteResponse> representantes,
        MedioContactoResponse email,
        DireccionResponse direccion
) {
}
