package ar.edu.utn.frba.dtos.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoResponse;

import java.util.List;
import java.util.UUID;

public record DonantePersonaJuridicaResponse(
        UUID id,
        TipoDonante tipoDonante,
        String razonSocial,
        TipoAsociacion tipo,
        RubroResponse rubro,
        List<RepresentanteResponse> representantes,
        MedioContactoResponse email,
        DireccionResponse direccion
) {
}
