package ar.edu.utn.frba.service.Donante;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import java.util.UUID;

public interface DonanteService {

    void procesarDonacion(DonacionProcesada donacion);
    boolean recalcularCategoria(Donante donante);
    void verificarMisionesCompletadas(Donante donante);
    void sincronizarPerfil(UUID donanteId, String nombre, TipoDonante tipoDonante, MedioContacto medioPreferido);
}
