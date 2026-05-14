package ar.edu.utn.frba.dtos.entidadBeneficiaria;

import ar.edu.utn.frba.dtos.donante.DireccionRequest;

import java.util.List;

public record EntidadBeneficiariaCreateRequest(
        String razonSocial,
        DireccionRequest direccion,
        TelefonoRequest telefono,
        List<EmailRequest> mails
) {
}

