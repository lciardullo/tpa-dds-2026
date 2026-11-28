package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

import java.util.List;

public interface DonacionesAdapter {

    List<Donacion> obtenerDonacionesAsignadas();

    EntidadBeneficiaria obtenerEntidadBeneficiaria(Long entidadId);

    Donacion obtenerDonacion(Long donacionId);

    DonacionSegmentadaApiResponse obtenerDonacionSegmentada(Long id);

}
