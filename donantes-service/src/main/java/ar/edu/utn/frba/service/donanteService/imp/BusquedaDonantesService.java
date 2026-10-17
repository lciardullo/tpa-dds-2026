package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaJuridicaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class BusquedaDonantesService {
    private final DonantePersonaRepository personas;
    private final DonantePersonaJuridicaRepository juridicas;

    public BusquedaDonantesService(DonantePersonaRepository personas, DonantePersonaJuridicaRepository juridicas) {
        this.personas = personas;
        this.juridicas = juridicas;
    }

    public record Opcion(UUID id, String etiqueta, String dni) {}

    public List<Opcion> buscar(String consulta) {
        String texto = consulta == null ? "" : consulta.trim();
        if (texto.length() > 100) throw new IllegalArgumentException("La búsqueda admite hasta 100 caracteres.");
        if (texto.matches("[0-9.\\s]+")) {
            String dni = DonantePersona.normalizarDni(texto);
            if (dni.length() < 3) return List.of();
            return personas.buscarPorDni(dni).stream().map(this::opcion).toList();
        }
        if (texto.length() < 3) return List.of();
        return juridicas.buscarPorRazonSocial(texto).stream()
                .map(p -> new Opcion(p.getDonante().getId(), p.getRazonSocial() + " · Persona jurídica", "")).toList();
    }

    public java.util.Optional<Opcion> porId(UUID id) {
        return personas.findByDonanteId(id).map(this::opcion).or(() -> juridicas.findByDonanteId(id)
                .map(p -> new Opcion(p.getDonante().getId(), p.getRazonSocial() + " · Persona jurídica", "")));
    }

    private Opcion opcion(DonantePersona p) {
        return new Opcion(p.getDonante().getId(), p.getNombre() + " " + p.getApellido() + " · DNI " + p.getNumeroDocumento(), p.getNumeroDocumento());
    }
}
