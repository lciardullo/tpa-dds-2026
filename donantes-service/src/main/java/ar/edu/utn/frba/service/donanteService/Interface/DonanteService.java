package ar.edu.utn.frba.service.donanteService.Interface;

import ar.edu.utn.frba.domain.donante.Donante;

import java.util.ArrayList;
import java.util.List;

public interface DonanteService {
    void registrarDonante(Donante donante);

    Donante obtenerDonante(String id);

    List<Donante> listarDonantes();
    void eliminarDonante(String id);

}
