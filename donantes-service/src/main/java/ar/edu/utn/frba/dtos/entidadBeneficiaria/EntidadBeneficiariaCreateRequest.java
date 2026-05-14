package ar.edu.utn.frba.dtos.entidadBeneficiaria;

import ar.edu.utn.frba.dtos.commonDto.EmailRequest;
import ar.edu.utn.frba.dtos.commonDto.TelefonoRequest;
import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;

import java.util.List;

public record EntidadBeneficiariaCreateRequest(
        String razonSocial,
        DireccionRequest direccion,
        TelefonoRequest telefono,
        List<EmailRequest> mails
) {
}

