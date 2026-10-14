package ar.edu.utn.frba.event;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.repository.imp.*;
import ar.edu.utn.frba.service.Donante.DonanteService;
import ar.edu.utn.frba.service.eventos.IncentivosEventProcessor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import(IncentivosEventProcessor.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class IncentivosEventTransactionTest {
    @Autowired IncentivosEventProcessor processor;
    @Autowired EventoIncentivosProcesadoRepository eventos;
    @Autowired DonanteJpaRepository donantes;
    @MockitoBean DonanteService servicio;

    @Test void falloDelNegocioRevierteLaMarcaParaPermitirReintento() {
        var perfil = new Donante();
        perfil.setDonanteId(UUID.randomUUID());
        perfil.setNombre("Antes del fallo");
        perfil.setTipoDonante(TipoDonante.PERSONA_HUMANA);
        perfil.setCategoriaActual(CategoriaDonante.COLABORADOR);
        perfil.setUltimaVersionPerfil(10);
        donantes.saveAndFlush(perfil);
        var e = new IncentivosEvent(UUID.randomUUID(), 5, "DONACION", perfil.getDonanteId(),
                "Perfil", "PERSONA_HUMANA", new MedioContacto(TipoMedio.EMAIL, "rollback@example.invalid"),
                1L, 1L, "Alimentos", 1, BigDecimal.TEN, "REGISTRADA", LocalDateTime.now());
        doAnswer(invocation -> {
            var actualizado = donantes.findByDonanteId(perfil.getDonanteId()).orElseThrow();
            actualizado.setTotalDonacionesHistoricas(1);
            donantes.saveAndFlush(actualizado);
            throw new IllegalStateException("Fallo después de escribir");
        }).when(servicio).procesarDonacion(any());
        assertThatThrownBy(() -> processor.procesar(e)).isInstanceOf(IllegalStateException.class);
        assertThat(eventos.existsById(e.eventoId())).isFalse();
        assertThat(donantes.findByDonanteId(perfil.getDonanteId()).orElseThrow().getTotalDonacionesHistoricas()).isZero();
        doNothing().when(servicio).procesarDonacion(any());
        processor.procesar(e);
        assertThat(eventos.existsById(e.eventoId())).isTrue();
        eventos.deleteById(e.eventoId());
        donantes.deleteById(perfil.getId());
    }
}
