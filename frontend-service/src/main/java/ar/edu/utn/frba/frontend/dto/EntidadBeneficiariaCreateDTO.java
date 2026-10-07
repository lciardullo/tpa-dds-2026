package ar.edu.utn.frba.frontend.dto;

import java.util.List;

// Body de POST /api/v1/entidades-beneficiarias (donantes-service).
public record EntidadBeneficiariaCreateDTO(
        String razonSocial,
        DireccionDTO direccion,
        ValorDTO telefono,
        List<ValorDTO> mails) {

    // El back usa { "valor": "..." } tanto para teléfono como para cada mail.
    public record ValorDTO(String valor) {
    }
}
