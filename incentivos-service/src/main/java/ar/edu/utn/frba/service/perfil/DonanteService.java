package ar.edu.utn.frba.service.perfil;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

public interface DonanteService {

    void procesarDonacion(DonacionProcesada donacion);
    boolean actualizarCategoria(Donante donante);
    void verificarMisionesCompletadas(Donante donante);
    void sincronizarPerfil(Long donanteId, String nombre, TipoDonante tipoDonante, MedioContacto medioPreferido);

}
