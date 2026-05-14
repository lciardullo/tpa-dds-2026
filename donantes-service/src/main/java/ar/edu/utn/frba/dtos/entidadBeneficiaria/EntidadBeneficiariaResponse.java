package ar.edu.utn.frba.dtos.entidadBeneficiaria;

import ar.edu.utn.frba.dtos.donante.DireccionResponse;

import java.util.List;

public record EntidadBeneficiariaResponse(
        String razonSocial,
        TelefonoResponse telefono,
        List<EmailResponse> mails,
        DireccionResponse direccion
){
}
