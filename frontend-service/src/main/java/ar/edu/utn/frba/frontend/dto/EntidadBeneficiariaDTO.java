package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntidadBeneficiariaDTO(
        Long id,
        String razonSocial,
        EntidadBeneficiariaCreateDTO.ValorDTO telefono,
        List<EntidadBeneficiariaCreateDTO.ValorDTO> mails,
        DireccionDTO direccion) {
}
