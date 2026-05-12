package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.service.donanteService.Interface.DonanteService;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DonanteServiceImp implements DonanteService {

    private Map<String, Donante> donantes = new HashMap<>();

    @Override
    public void registrarDonante(Donante donante) {
        validarDonante(donante);

        if (donantes.containsKey(donante.getId())) {
            throw new RuntimeException("Ya existe un donante con ese ID");
        }

        donantes.put(donante.getId(), donante);
    }

    @Override
    public Donante obtenerDonante(String id) {
        Donante donante = donantes.get(id);

        if (donante == null) {
            throw new RuntimeException("Donante no encontrado");
        }

        return donante;
    }

    @Override
    public List<Donante> listarDonantes() {
        return new ArrayList<>(donantes.values());
    }

    @Override
    public void eliminarDonante(String id) {
        if (!donantes.containsKey(id)) {
            throw new RuntimeException("No existe el donante a eliminar");
        }

        donantes.remove(id);
    }

    private void validarDonante(Donante donante) {
        if (donante == null) {
            throw new RuntimeException("El donante no puede ser null");
        }

        if (donante.getId() == null || donante.getId().isEmpty()) {
            throw new RuntimeException("El donante debe tener un ID");
        }

        if (donante.getMedioPreferido() == null) {
            throw new RuntimeException("Debe tener un medio de contacto preferido");
        }
    }
}
