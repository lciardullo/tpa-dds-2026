package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

import ar.edu.utn.frba.domain.direccion.Direccion;

public record Donacion(
        Long idDonacion,
        String descripcion,
        Donante donante,
        EntidadBeneficiaria entidadBeneficiaria,
        Direccion direccionEntrega,
        Double pesoKg,
        Double volumenM3,
        Long idDonacionSegmentada
) {
    public Donacion(Long id, String descripcion, Donante donante) {
        this(id, descripcion, donante, null, null, null, null, null);
    }

    public Donacion(Long idDonacion,
                    String descripcion,
                    Donante donante,
                    EntidadBeneficiaria entidadBeneficiaria,
                    Direccion direccionEntrega,
                    Double pesoKg,
                    Double volumenM3) {
        this(idDonacion, descripcion, donante, entidadBeneficiaria, direccionEntrega, pesoKg, volumenM3, null);
    }
}
