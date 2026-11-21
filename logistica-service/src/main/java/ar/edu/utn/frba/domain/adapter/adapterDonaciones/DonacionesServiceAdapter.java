package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DonacionesServiceAdapter implements DonacionesAdapter {

    private final DonacionesClient donacionesClient;

    public DonacionesServiceAdapter(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
    }

    @Override
    public List<Donacion> obtenerDonacionesAsignadas() {
        return donacionesClient.obtenerDonacionesAsignadas();
    }

    @Override
    public EntidadBeneficiaria obtenerEntidadBeneficiaria(Long entidadId) {
        return donacionesClient.obtenerEntidadBeneficiaria(entidadId);
    }

    @Override
    public Donacion obtenerDonacion(Long donacionId) {
        return donacionesClient.obtenerDonacion(donacionId);
    }

    @Override
    public DonacionSegmentadaApiResponse obtenerDonacionSegmentada(Long id) {
        return donacionesClient.obtenerDonacionSegmentada(id);
    }
}
