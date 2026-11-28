package ar.edu.utn.frba.service.asignacionDeDonacionesService.imp;

import ar.edu.utn.frba.domain.asignacion.ResultadoAsignacion;
import ar.edu.utn.frba.domain.asignacion.ResultadoEjecucionAsignacion;
import ar.edu.utn.frba.domain.asignacion.SelectorDeAsignaciones;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.dtos.asignacion.RankingAsignacionResponse;
import ar.edu.utn.frba.dtos.asignacion.CandidatoResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.mappers.CommonDtoMapper;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.service.asignacionDeDonacionesService.interfaces.AsignacionDeDonacionesService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static ar.edu.utn.frba.mappers.CommonDtoMapper.toDireccionResponse;
import static ar.edu.utn.frba.mappers.CommonDtoMapper.toTelefonoResponse;

@Service
@Transactional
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
        donacion.validarNoVencida();

        if (donacion.getEstadoActual() == null || !(donacion.getEstadoActual() instanceof EnDeposito)) {
            throw new BusinessException("La donacion debe estar en deposito para generar ranking. Estado actual: "
                    + donacion.getEstadoActual());
        }

        ResultadoEjecucionAsignacion resultado = selectorDeAsignaciones.ejecutarMatchmaking(
                algoritmo,
                donacion,
                entidadRepository.findAll()
        );

        List<ResultadoAsignacion> entidadesCandidatas = resultado.getCandidatosParaSeleccionFinal();
        donacion.setListaCandidatos(entidadesCandidatas);
        donacionRepository.saveSegmentadaIndividual(donacion);

        return new RankingAsignacionResponse(
                resultado.getAlgoritmoSolicitado(),
                toCandidatoResponses(resultado.getCandidatosPorAlgoritmo().get(TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA), donacion.getSubCategoria().getId()),
                toCandidatoResponses(resultado.getCandidatosPorAlgoritmo().get(TipoAlgoritmoAsignacion.PRIORIDAD_SUB_ATENDIDOS), donacion.getSubCategoria().getId()),
                toCandidatoResponses(resultado.getCoincidencias(), donacion.getSubCategoria().getId()),
                toCandidatoResponses(resultado.getCandidatosParaSeleccionFinal(), donacion.getSubCategoria().getId())
        );
    }

    @Override
    public void obtenerCandidatosNocturno() {
        List<DonacionSegmentada> donacionesPendientes = donacionRepository.buscarPorEstado(new EnDeposito());
        List<EntidadBeneficiaria> todasLasEntidades = entidadRepository.findAll();

        for (DonacionSegmentada donacion : donacionesPendientes) {
            List<ResultadoAsignacion> candidatos = selectorDeAsignaciones.buscarCandidatos(donacion, todasLasEntidades);
            donacion.setListaCandidatos(candidatos);
            donacionRepository.saveSegmentadaIndividual(donacion);
        }
    }

    private DonacionSegmentada getDonacionSegmentadaOrThrow(Long id) {
        return donacionRepository.findSegmentadaById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donacion segmentada con id " + id));
    }

    /*private EntidadBeneficiariaResponse toResponse(ResultadoAsignacion resultadoAsignacion) {
        EntidadBeneficiaria entidad = resultadoAsignacion.getEntidad();

        return new EntidadBeneficiariaResponse(
                entidad.getId(),
                entidad.getRazonSocial(),
                toTelefonoResponse(entidad.getTelefono()),
                entidad.getMails().stream().map(CommonDtoMapper::toEmailResponse).toList(),
                toDireccionResponse(entidad.getDireccion()),
                resultadoAsignacion.getPuntuacion()
        );
    }

    private List<EntidadBeneficiariaResponse> toResponses(List<EntidadBeneficiaria> entidades) {
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream().map(this::toResponse).toList();
    }
*/
    private EntidadBeneficiariaResponse toEntidadResponse(EntidadBeneficiaria entidad) {
        return new EntidadBeneficiariaResponse(
                entidad.getId(),
                entidad.getRazonSocial(),
                toTelefonoResponse(entidad.getTelefono()),
                entidad.getMails().stream().map(CommonDtoMapper::toEmailResponse).toList(),
                toDireccionResponse(entidad.getDireccion())
        );
    }

    private CandidatoResponse toCandidatoResponse(ResultadoAsignacion res, Long subcategoriaId) {
        EntidadBeneficiariaResponse entidadDto = this.toEntidadResponse(res.getEntidad());
        return new CandidatoResponse(entidadDto, res.getPuntuacion(), res.getEntidad().getNecesidadesActivas().stream()
                .filter(n -> !n.estaSatisfecha() && java.util.Objects.equals(n.getSubCategoria().getId(), subcategoriaId))
                .map(n -> new CandidatoResponse.NecesidadCandidataResponse(n.getId(), n.getDescripcion(), n.getCantPendiente()))
                .toList());
    }

    private List<CandidatoResponse> toCandidatoResponses(List<ResultadoAsignacion> resultados, Long subcategoriaId) {
        if (resultados == null) {
            return List.of();
        }
        return resultados.stream().map(r -> toCandidatoResponse(r, subcategoriaId)).toList();
    }
}
