package ar.edu.utn.frba.config;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.dtos.monitoreo.ReporteUbicacionRequest;
import ar.edu.utn.frba.integration.traccar.PosicionTraccarRequest;
import ar.edu.utn.frba.repositories.camion.imp.CamionRepositoryImp;
import ar.edu.utn.frba.repositories.monitoreo.imp.UbicacionCamionRepositoryImp;
import ar.edu.utn.frba.service.monitoreo.imp.MonitoreoCamionServiceImp;
import ar.edu.utn.frba.service.monitoreo.imp.RecepcionTraccarService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "TEST_MONGO_URI", matches = ".+")
class MongoMonitoreoIntegrationTest {
    @Test void persisteElGpsYLaUltimaPosicionNoRetrocedeConReportesAtrasados() {
        String database = "gps_test_" + UUID.randomUUID().toString().replace("-", "");
        try (var client = new MongoConfig().mongoClient(System.getenv("TEST_MONGO_URI"))) {
            try {
                var datastore = new MongoConfig().datastore(client, database);
                var sequence = new MongoSequenceService(client, database);
                var camiones = new CamionRepositoryImp(datastore, sequence);
                var ubicaciones = new UbicacionCamionRepositoryImp(datastore, sequence);
                var monitoreo = new MonitoreoCamionServiceImp(ubicaciones, camiones);
                var recepcion = new RecepcionTraccarService(camiones, ubicaciones, monitoreo);
                var camion = new Camion("GPS-TEST", 20, 3, 1000);
                camion.setIdentificadorGps("celular-test");
                camiones.save(camion);
                assertEquals("celular-test", camiones.findById(camion.getId()).orElseThrow().getIdentificadorGps());
                var reporte = new PosicionTraccarRequest(new PosicionTraccarRequest.Dispositivo("celular-test"),
                        new PosicionTraccarRequest.Posicion(true, -34.6, -58.4, 10.0, Instant.now()));
                recepcion.recibir(reporte);
                recepcion.recibir(reporte);
                assertEquals(1, ubicaciones.findByCamionId(camion.getId()).size());
                // Otro productor puede enviar despues un reporte con una hora GPS anterior.
                monitoreo.registrarUbicacion(new ReporteUbicacionRequest(camion.getId(), 0.0, 0.0, 0.0,
                        LocalDateTime.now().minusHours(1)));
                var actual = monitoreo.obtenerUltimaUbicacionDeCamion(camion.getId());
                assertEquals(-34.6, actual.latitud());
                assertEquals(18.52, actual.velocidadKmh(), 0.001);
            } finally {
                client.getDatabase(database).drop();
            }
        }
    }
}
