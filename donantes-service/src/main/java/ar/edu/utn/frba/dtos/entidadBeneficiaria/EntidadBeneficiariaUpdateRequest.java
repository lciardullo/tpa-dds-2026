package ar.edu.utn.frba.dtos.entidadBeneficiaria;

import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;
import ar.edu.utn.frba.dtos.commonDto.EmailRequest;
import ar.edu.utn.frba.dtos.commonDto.TelefonoRequest;

import java.util.List;

public record EntidadBeneficiariaUpdateRequest(
        long id,
        String razonSocial,
        DireccionRequest direccion,
        TelefonoRequest telefono,
        List<EmailRequest> mails
) {}
