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
    public void marcarListaParaEntregar(Long donacionId) {
        donacionesClient.marcarListaParaEntregar(donacionId);
    }

    @Override
    public void marcarEnTraslado(Long donacionId) {
        donacionesClient.marcarEnTraslado(donacionId);
    }

    @Override
    public void marcarEntregada(Long donacionId) {
        donacionesClient.marcarEntregada(donacionId);
    }

    @Override
    public void marcarEntregaFallida(Long donacionId) {
        donacionesClient.marcarEntregaFallida(donacionId);
    }

    @Override
    public void marcarEnDeposito(Long donacionId) {
        donacionesClient.marcarEnDeposito(donacionId);
    }

    @Override
    public void replanificar(Long donacionId) {
        donacionesClient.replanificar(donacionId);
    }
}
