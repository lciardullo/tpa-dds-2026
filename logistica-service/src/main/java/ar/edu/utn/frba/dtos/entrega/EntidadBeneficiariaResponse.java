package ar.edu.utn.frba.dtos.entrega;

import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.commonDto.EmailResponse;
import ar.edu.utn.frba.dtos.commonDto.TelefonoResponse;

import java.util.List;

public record EntidadBeneficiariaResponse(
    Long id,
    String razonSocial,
    TelefonoResponse telefono,
    List<EmailResponse> mails,
    DireccionResponse direccion
){
}

