package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

import java.util.List;

public interface DonacionesAdapter {

    List<Donacion> obtenerDonacionesAsignadas();

    EntidadBeneficiaria obtenerEntidadBeneficiaria(Long entidadId);

    Donacion obtenerDonacion(Long donacionId);

    void marcarListaParaEntregar(Long donacionId);

    void marcarEnTraslado(Long donacionId);

    void marcarEntregada(Long donacionId);

    void marcarEntregaFallida(Long donacionId);

    void marcarEnDeposito(Long donacionId);

    void replanificar(Long donacionId);
}
