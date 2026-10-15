package ar.edu.utn.frba.service.monitoreo.imp;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.monitoreo.UbicacionCamion;
import ar.edu.utn.frba.dtos.monitoreo.ReporteUbicacionRequest;
import ar.edu.utn.frba.dtos.monitoreo.UbicacionCamionResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.monitoreo.Interface.UbicacionCamionRepository;
import ar.edu.utn.frba.service.monitoreo.Interface.MonitoreoCamionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MonitoreoCamionServiceImp implements MonitoreoCamionService {

    private final UbicacionCamionRepository ubicacionCamionRepository;
    private final CamionRepository camionRepository;

    public MonitoreoCamionServiceImp(UbicacionCamionRepository ubicacionCamionRepository,
                                     CamionRepository camionRepository) {
        this.ubicacionCamionRepository = ubicacionCamionRepository;
        this.camionRepository = camionRepository;
    }

    @Override
    public UbicacionCamionResponse registrarUbicacion(ReporteUbicacionRequest request) {
        validarReporte(request);

        Camion camion = camionRepository.findById(request.camionId())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro camion con id " + request.camionId()));

        if (!camion.isActivo()) {
            throw new BusinessException("No se puede reportar ubicacion para un camion inactivo");
        }

        UbicacionCamion ubicacion = new UbicacionCamion(
                request.camionId(),
                request.latitud(),
                request.longitud(),
                request.velocidadKmh(),
                request.fechaHora() == null ? LocalDateTime.now() : request.fechaHora()
        );

        return toResponse(ubicacionCamionRepository.save(ubicacion));
    }

    @Override
    public List<UbicacionCamionResponse> obtenerUltimasUbicaciones() {
        return camionRepository.findAll().stream()
                .flatMap(camion -> ubicacionCamionRepository.findUltimaByCamionId(camion.getId()).stream())
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UbicacionCamionResponse obtenerUltimaUbicacionDeCamion(Long camionId) {
        return ubicacionCamionRepository.findUltimaByCamionId(camionId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No hay ubicaciones registradas para el camion " + camionId));
    }

    private void validarReporte(ReporteUbicacionRequest request) {
        if (request == null) {
            throw new BusinessException("El body del reporte de ubicacion es obligatorio");
        }

        if (request.camionId() == null) {
            throw new BusinessException("El id del camion es obligatorio");
        }

        if (request.latitud() == null || !Double.isFinite(request.latitud()) || request.latitud() < -90 || request.latitud() > 90) {
            throw new BusinessException("La latitud debe estar entre -90 y 90");
        }

        if (request.longitud() == null || !Double.isFinite(request.longitud()) || request.longitud() < -180 || request.longitud() > 180) {
            throw new BusinessException("La longitud debe estar entre -180 y 180");
        }

        if (request.velocidadKmh() != null && (!Double.isFinite(request.velocidadKmh()) || request.velocidadKmh() < 0)) {
            throw new BusinessException("La velocidad no puede ser negativa");
        }
    }

    private UbicacionCamionResponse toResponse(UbicacionCamion ubicacion) {
        return new UbicacionCamionResponse(
                ubicacion.getId(),
                ubicacion.getCamionId(),
                ubicacion.getLatitud(),
                ubicacion.getLongitud(),
                ubicacion.getVelocidadKmh(),
                ubicacion.getFechaHoraRecepcion(),
                ubicacion.getFechaHoraReporte()
        );
    }
}
