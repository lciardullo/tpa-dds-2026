package ar.edu.utn.frba.service.mision.imp;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.TipoMision;
import ar.edu.utn.frba.domain.insignia.Insignia;
import ar.edu.utn.frba.domain.mision.Mision;
import ar.edu.utn.frba.domain.mision.MisionCompletitud;
import ar.edu.utn.frba.domain.mision.MisionDonacionesExitosas;
import ar.edu.utn.frba.domain.mision.MisionHabilDonador;
import ar.edu.utn.frba.domain.mision.MisionRacha;
import ar.edu.utn.frba.dto.request.InsigniaCreateRequest;
import ar.edu.utn.frba.dto.request.MisionCreateRequest;
import ar.edu.utn.frba.dto.response.InsigniaResponse;
import ar.edu.utn.frba.dto.response.MisionCatalogoResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repository.MisionRepository;
import ar.edu.utn.frba.repository.imp.MisionJpaRepository;
import ar.edu.utn.frba.repository.imp.ProgresoMisionJpaRepository;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import ar.edu.utn.frba.service.mision.MisionCatalogoService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class MisionCatalogoServiceImp implements MisionCatalogoService {

    private final MisionJpaRepository misionRepository;
    private final ProgresoMisionJpaRepository progresos;

    public MisionCatalogoServiceImp(MisionJpaRepository misionRepository, ProgresoMisionJpaRepository progresos) {
        this.misionRepository = misionRepository;
        this.progresos = progresos;
    }

    @Override
    public MisionCatalogoResponse crearMision(MisionCreateRequest request) {
        validarRequest(request);

        TipoMision tipoMision = parseTipo(request.tipo());
        CategoriaDonante categoria = parseCategoria(request.categoria());
        if (misionRepository.existsByCategoriaAndOrdenAndEliminadaFalse(categoria, request.orden()))
            throw new BusinessException("Ya existe una misión con ese orden en la categoría. Elegí otro orden.");

        Mision mision = crearSegunTipo(tipoMision);
        mision.setNombre(request.nombre());
        mision.setDescripcion(request.descripcion());
        mision.setCategoria(categoria);
        mision.setOrden(request.orden());
        mision.setObjetivo(request.objetivo());
        mision.setActiva(request.activa());
        mision.setInsignia(toInsignia(request.insignia()));

        misionRepository.saveAndFlush(mision);
        if (Boolean.TRUE.equals(mision.getActiva()))
            progresos.asignarAExistentes(mision.getId(), mision.getObjetivo());
        return toResponse(mision, tipoMision);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MisionCatalogoResponse> obtenerMisiones() {
        return misionRepository.findAll().stream()
                .filter(mision -> !mision.isEliminada())
                .sorted(java.util.Comparator.comparing(Mision::getCategoria, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder()))
                        .thenComparingInt(Mision::getOrden).thenComparing(Mision::getId))
                .map(mision -> toResponse(mision, inferirTipo(mision)))
                .toList();
    }

    @Override
    public void eliminarMision(Long id) {
        var mision = misionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe la misión elegida."));
        mision.setActiva(false);
        mision.setEliminada(true);
    }

    @Override
    public void actualizarImagen(Long id, String imagenUrl) {
        if (imagenUrl == null || !imagenUrl.matches("/imagenes/[0-9a-f-]{36}\\.(jpg|png)"))
            throw new BusinessException("Cargá una imagen JPEG o PNG desde el formulario.");
        var mision = misionRepository.findById(id).filter(m -> !m.isEliminada())
                .orElseThrow(() -> new ResourceNotFoundException("No existe la misión elegida."));
        mision.getInsignia().setImagenBaseUrl(imagenUrl);
    }

    private void validarRequest(MisionCreateRequest request) {
        if (request == null) {
            throw new BusinessException("El body de la mision es obligatorio");
        }
        if (request.tipo() == null || request.tipo().isBlank()) {
            throw new BusinessException("El tipo de mision es obligatorio");
        }
        if (request.nombre() == null || request.nombre().isBlank()) {
            throw new BusinessException("El nombre de la mision es obligatorio");
        }
        if (request.descripcion() == null || request.descripcion().isBlank()) {
            throw new BusinessException("La descripcion de la mision es obligatoria");
        }
        if (request.categoria() == null || request.categoria().isBlank()) {
            throw new BusinessException("La categoria de la mision es obligatoria");
        }
        if (request.orden() == null || request.orden() <= 0) {
            throw new BusinessException("El orden de la mision debe ser mayor a cero");
        }
        if (request.objetivo() == null || request.objetivo() <= 0) {
            throw new BusinessException("El objetivo de la mision debe ser mayor a cero");
        }
        if (request.activa() == null) {
            throw new BusinessException("El estado activa de la mision es obligatorio");
        }
        if (request.insignia() == null) {
            throw new BusinessException("La insignia de la mision es obligatoria");
        }
        if (request.insignia().nombre() == null || request.insignia().nombre().isBlank()) {
            throw new BusinessException("El nombre de la insignia es obligatorio");
        }
    }

    private TipoMision parseTipo(String tipo) {
        try {
            return TipoMision.valueOf(tipo.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Tipo de mision invalido: " + tipo);
        }
    }

    private CategoriaDonante parseCategoria(String categoria) {
        try {
            return CategoriaDonante.valueOf(categoria.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Categoria de donante invalida: " + categoria);
        }
    }

    private Mision crearSegunTipo(TipoMision tipoMision) {
        return switch (tipoMision) {
            case RACHA -> new MisionRacha();
            case COMPLETITUD -> new MisionCompletitud();
            case HABIL_DONADOR -> new MisionHabilDonador();
            case DONACIONES_EXITOSAS -> new MisionDonacionesExitosas();
        };
    }

    private Insignia toInsignia(InsigniaCreateRequest request) {
        Insignia insignia = new Insignia();
        insignia.setNombre(request.nombre());
        insignia.setDescripcion(request.descripcion());
        insignia.setImagenBaseUrl(request.imagenBaseUrl());
        return insignia;
    }

    private MisionCatalogoResponse toResponse(Mision mision, TipoMision tipoMision) {
        InsigniaResponse insigniaResponse = null;
        if (mision.getInsignia() != null) {
            insigniaResponse = new InsigniaResponse();
            insigniaResponse.id = mision.getInsignia().getId();
            insigniaResponse.nombre = mision.getInsignia().getNombre();
            insigniaResponse.descripcion = mision.getInsignia().getDescripcion();
            insigniaResponse.imagenBaseUrl = mision.getInsignia().getImagenBaseUrl();
        }

        return new MisionCatalogoResponse(
                mision.getId(),
                tipoMision.name(),
                mision.getNombre(),
                mision.getDescripcion(),
                mision.getCategoria() != null ? mision.getCategoria().name() : null,
                mision.getOrden(),
                mision.getObjetivo(),
                mision.getActiva(),
                insigniaResponse
        );
    }

    private TipoMision inferirTipo(Mision mision) {
        if (mision instanceof MisionRacha) {
            return TipoMision.RACHA;
        }
        if (mision instanceof MisionCompletitud) {
            return TipoMision.COMPLETITUD;
        }
        if (mision instanceof MisionHabilDonador) {
            return TipoMision.HABIL_DONADOR;
        }
        if (mision instanceof MisionDonacionesExitosas) {
            return TipoMision.DONACIONES_EXITOSAS;
        }
        throw new BusinessException("Tipo de mision no soportado");
    }
}
