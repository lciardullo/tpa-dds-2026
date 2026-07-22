package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

import ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.direccion.Direccion;

import java.util.List;

public record EntidadBeneficiaria(
        Long id,
        String razonSocial,
        MedioContacto telefono,
        List<MedioContacto> mails,
        Direccion direccion
) {
}
