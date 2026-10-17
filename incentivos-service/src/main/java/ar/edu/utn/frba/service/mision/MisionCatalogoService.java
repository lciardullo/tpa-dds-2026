package ar.edu.utn.frba.service.mision;

import ar.edu.utn.frba.dto.request.MisionCreateRequest;
import ar.edu.utn.frba.dto.response.MisionCatalogoResponse;

import java.util.List;

public interface MisionCatalogoService {

    MisionCatalogoResponse crearMision(MisionCreateRequest request);

    List<MisionCatalogoResponse> obtenerMisiones();

    void eliminarMision(Long id);

    void actualizarImagen(Long id, String imagenUrl);
}
