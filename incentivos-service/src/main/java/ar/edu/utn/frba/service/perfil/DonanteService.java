package ar.edu.utn.frba.service.perfil;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;

public interface DonanteService {

    void procesarDonacion(DonacionProcesada donacion);
    boolean actualizarCategoria(Donante donante);
    void verificarMisionesCompletadas(Donante donante);

}
