package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.event.outbox.*;
import ar.edu.utn.frba.event.IncentivosEvent;
import ar.edu.utn.frba.domain.adapter.adapterIncentivos.DonantePerfilSyncRequest;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.donante.imp.DonanteRepositoryImp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.*;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import({IncentivosOutboxStore.class, DonanteRepositoryImp.class, IncentivosOutboxIntegrationTest.JsonConfig.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class IncentivosOutboxIntegrationTest {
    @org.springframework.boot.test.context.TestConfiguration static class JsonConfig {
        @Bean ObjectMapper mapper() { return new ObjectMapper(); }
    }
    @Autowired IncentivosEventStore store;
    @Autowired IncentivosOutboxRepository eventos;
    @Autowired DonanteRepository donantes;
    @Autowired PlatformTransactionManager transactions;
    @Autowired ObjectMapper mapper;

    @Test void rollbackDeNegocioTambienRevierteEvento() {
        long previos = eventos.count();
        var id = new java.util.concurrent.atomic.AtomicReference<java.util.UUID>();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var donante = donantes.save(new Donante("Rollback Rabbit", new MedioContacto(TipoMedio.EMAIL, "rollback@example.invalid")));
            id.set(donante.getId());
            store.guardarPerfil(new DonantePerfilSyncRequest(donante.getId(), donante.getNombre(), "PERSONA_HUMANA", donante.getMedioPreferido()));
            tx.setRollbackOnly();
        });
        assertThat(eventos.count()).isEqualTo(previos);
        assertThat(donantes.findById(id.get())).isEmpty();
    }

    @Test void commitDeNegocioDejaEventoDurableConSnapshot() {
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var donante = donantes.save(new Donante("Commit Rabbit", new MedioContacto(TipoMedio.EMAIL, "commit@example.invalid")));
            store.guardarPerfil(new DonantePerfilSyncRequest(donante.getId(), donante.getNombre(), "PERSONA_HUMANA", donante.getMedioPreferido()));
        });
        var entry = eventos.findAll().getLast();
        var evento = mapper.readValue(entry.getPayload(), IncentivosEvent.class);
        assertThat(entry.isEnviado()).isFalse();
        assertThat(evento.eventoId()).isEqualTo(entry.getEventoId());
        assertThat(evento.versionPerfil()).isEqualTo(entry.getId());
        assertThat(donantes.findById(evento.donanteId())).isPresent();
        eventos.deleteById(entry.getId());
    }
}
