package ar.edu.utn.frba.dtos.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;

import java.util.List;

public record DonantePersonaJuridicaCreateRequest(
        String razonSocial,
        TipoAsociacion tipo,
        RubroRequest rubro,
        List<RepresentanteRequest> representantes,
        DireccionRequest direccion,
        MedioContactoRequest email
) {
}
