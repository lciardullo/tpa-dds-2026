package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.imp.NecesidadJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional
public class CoberturaNecesidadesService {
    private final NecesidadJpaRepository necesidades;

    public CoberturaNecesidadesService(NecesidadJpaRepository necesidades) {
        this.necesidades = necesidades;
    }

    public Necesidad seleccionar(Long id, Long entidadId, Long subcategoriaId) {
        if (id == null) throw new BusinessException("Elegí la necesidad que cubrirá la donación");
        Necesidad necesidad = necesidades.buscarParaActualizar(id)
                .filter(Necesidad::estaActiva)
                .orElseThrow(() -> new BusinessException("La necesidad elegida no existe"));
        if (necesidad.getEntidadBeneficiaria() == null
                || !entidadId.equals(necesidad.getEntidadBeneficiaria().getId())
                || !subcategoriaId.equals(necesidad.getSubCategoria().getId()))
            throw new BusinessException("La necesidad no corresponde a la entidad y subcategoría de la donación");
        necesidad.renovarPeriodo(Necesidad.hoy());
        if (necesidad.estaSatisfecha()) throw new BusinessException("La necesidad elegida ya está cubierta");
        return necesidad;
    }

    // Se ejecuta con el segmento bloqueado y en la misma transacción que su cambio de estado.
    public void actualizarRecepcion(DonacionSegmentada segmento, String estado, LocalDate fecha) {
        if (segmento.getNecesidad() == null) return; // Las entregas anteriores a N6 no tienen imputación.
        Necesidad necesidad = necesidades.buscarParaActualizar(segmento.getNecesidad().getId()).orElseThrow();
        double imputada = segmento.getCantidadImputada() == null ? 0 : segmento.getCantidadImputada();
        if ("Entregada".equals(estado) && imputada == 0) {
            double cantidad = segmento.getCantidadTotal().doubleValue();
            necesidad.ajustarRecepcion(cantidad, fecha, Necesidad.hoy());
            segmento.setCantidadImputada(cantidad);
            segmento.setFechaRecepcionImputada(fecha);
        } else if (!"Entregada".equals(estado) && imputada > 0) {
            necesidad.ajustarRecepcion(-imputada, segmento.getFechaRecepcionImputada(), Necesidad.hoy());
            segmento.setCantidadImputada(0.0);
            segmento.setFechaRecepcionImputada(null);
        }
    }

    public void renovar(Long id, LocalDate hoy) {
        necesidades.buscarParaActualizar(id).filter(Necesidad::estaActiva).ifPresent(n -> n.renovarPeriodo(hoy));
    }

    public boolean darDeBaja(Long entidadId, Long necesidadId) {
        var necesidad = necesidades.buscarParaActualizar(necesidadId)
                .filter(n -> n.getEntidadBeneficiaria() != null && entidadId.equals(n.getEntidadBeneficiaria().getId()));
        necesidad.ifPresent(Necesidad::darDeBaja);
        return necesidad.isPresent();
    }
}
