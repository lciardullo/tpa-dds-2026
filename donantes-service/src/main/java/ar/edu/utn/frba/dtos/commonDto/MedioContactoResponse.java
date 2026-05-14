package ar.edu.utn.frba.dtos.commonDto;

import ar.edu.utn.frba.domain.enumeracion.TipoMedio;

public record MedioContactoResponse(
        TipoMedio tipo,
        String valor
) {
}

