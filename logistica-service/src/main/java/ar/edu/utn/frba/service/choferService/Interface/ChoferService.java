package ar.edu.utn.frba.service.choferService.Interface;

import ar.edu.utn.frba.dtos.chofer.ChoferCreateRequest;
import ar.edu.utn.frba.dtos.chofer.ChoferResponse;
import ar.edu.utn.frba.dtos.chofer.ChoferUpdateRequest;

import java.util.List;

public interface ChoferService {

    List<ChoferResponse> findAll();

    record PaginaChoferes(List<ChoferResponse> content, int number, boolean last, int totalPages) {}

    PaginaChoferes buscar(String buscar, int pagina, int tamanio);

    ChoferResponse findById(Long id);

    ChoferResponse create(ChoferCreateRequest request);

    ChoferResponse update(ChoferUpdateRequest request);

    ChoferResponse darDeBaja(Long id);

    void deleteById(Long id);
}
