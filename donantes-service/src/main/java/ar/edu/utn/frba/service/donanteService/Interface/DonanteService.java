package ar.edu.utn.frba.service.donanteService.Interface;

import ar.edu.utn.frba.domain.donante.Donante;

import java.util.List;

public interface DonanteService {
    List<Donante> findAll();
    List<Donante> donantesSinInteraccionEnLosUltimos20Dias();
    void notificarDonanteSinInteraccion(Donante donante);
}
