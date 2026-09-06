package ar.edu.utn.frba.dtos.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;
import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;

import java.util.List;
import java.util.UUID;

public record DonantePersonaJuridicaUpdateRequest(
        UUID id,
        String razonSocial,
        TipoAsociacion tipo,
        RubroRequest rubro,
        List<RepresentanteRequest> representantes,
        DireccionRequest direccion,
        MedioContactoRequest email
) {}
