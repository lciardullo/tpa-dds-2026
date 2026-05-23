package ar.edu.utn.frba.service.asignacionDeDonacionesService.imp;

import ar.edu.utn.frba.domain.asignacion.ResultadoEjecucionAsignacion;
import ar.edu.utn.frba.domain.asignacion.SelectorDeAsignaciones;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.dtos.asignacion.RankingAsignacionResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.mappers.CommonDtoMapper;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.service.asignacionDeDonacionesService.interfaces.AsignacionDeDonacionesService;
import org.springframework.stereotype.Service;

import java.util.List;

import static ar.edu.utn.frba.mappers.CommonDtoMapper.toDireccionResponse;
import static ar.edu.utn.frba.mappers.CommonDtoMapper.toTelefonoResponse;

@Service
public class AsignacionDeDonacionesServiceImp implements AsignacionDeDonacionesService {

    private final DonacionRepository donacionRepository;
    private final EntidadBeneficiariaRepository entidadRepository;
    private final SelectorDeAsignaciones selectorDeAsignaciones;

    public AsignacionDeDonacionesServiceImp(
            DonacionRepository donacionRepository,
            EntidadBeneficiariaRepository entidadRepository,
            SelectorDeAsignaciones selectorDeAsignaciones
    ) {
        this.donacionRepository = donacionRepository;
        this.entidadRepository = entidadRepository;
        this.selectorDeAsignaciones = selectorDeAsignaciones;
    }

    @Override
    public RankingAsignacionResponse obtenerRankingDeAsignacion(Long donacionSegmentadaId, TipoAlgoritmoAsignacion algoritmo) {
        DonacionSegmentada donacion = getDonacionSegmentadaOrThrow(donacionSegmentadaId);

        if (donacion.getEstadoActual() == null || !(donacion.getEstadoActual() instanceof EnDeposito)) {
            throw new BusinessException("La donacion debe estar en deposito para generar ranking. Estado actual: "
                    + donacion.getEstadoActual());
        }

        ResultadoEjecucionAsignacion resultado = selectorDeAsignaciones.ejecutarMatchmaking(
                algoritmo,
                donacion,
                entidadRepository.findAll()
        );

        donacion.setListaCandidatos(resultado.getCandidatosParaSeleccionFinal());
        donacionRepository.saveSegmentadaIndividual(donacion);

        return new RankingAsignacionResponse(
                resultado.getAlgoritmoSolicitado(),
                toResponses(resultado.getCandidatosPorAlgoritmo().get(TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA)),
                toResponses(resultado.getCandidatosPorAlgoritmo().get(TipoAlgoritmoAsignacion.PRIORIDAD_SUB_ATENDIDOS)),
                toResponses(resultado.getCoincidencias()),
                toResponses(resultado.getCandidatosParaSeleccionFinal())
        );
    }

    @Override
    public void obtenerCandidatosNocturno() {
        List<DonacionSegmentada> donacionesPendientes = donacionRepository.buscarPorEstado(new EnDeposito());
        List<EntidadBeneficiaria> todasLasEntidades = entidadRepository.findAll();

        for (DonacionSegmentada donacion : donacionesPendientes) {
            List<EntidadBeneficiaria> candidatos = selectorDeAsignaciones.buscarCandidatos(donacion, todasLasEntidades);
            donacion.setListaCandidatos(candidatos);
            donacionRepository.saveSegmentadaIndividual(donacion);
        }
    }

    private DonacionSegmentada getDonacionSegmentadaOrThrow(Long id) {
        return donacionRepository.findSegmentadasByDonacionId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donacion segmentada con id " + id));
    }

    private EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria) {
        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.getId(),
                entidadBeneficiaria.getRazonSocial(),
                toTelefonoResponse(entidadBeneficiaria.getTelefono()),
                entidadBeneficiaria.getMails().stream().map(CommonDtoMapper::toEmailResponse).toList(),
                toDireccionResponse(entidadBeneficiaria.getDireccion())
        );
    }

    private List<EntidadBeneficiariaResponse> toResponses(List<EntidadBeneficiaria> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(this::toResponse).toList();
    }
}
