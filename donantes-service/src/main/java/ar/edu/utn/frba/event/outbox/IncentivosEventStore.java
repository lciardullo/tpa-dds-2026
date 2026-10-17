package ar.edu.utn.frba.event.outbox;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.DonacionProcesadaRequest;
import ar.edu.utn.frba.domain.adapter.adapterIncentivos.DonantePerfilSyncRequest;

public interface IncentivosEventStore {
    void guardarPerfil(DonantePerfilSyncRequest perfil);
    void guardarDonacion(DonantePerfilSyncRequest perfil, DonacionProcesadaRequest donacion);
}
