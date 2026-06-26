package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.client.planificador.PlanificadorRutasClient;
import ar.edu.utn.frba.dtos.planRoute.DeliveryDto;
import ar.edu.utn.frba.dtos.planRoute.PlanRouteRequestDto;
import ar.edu.utn.frba.dtos.planRoute.PlanRouteResponseDto;
import ar.edu.utn.frba.dtos.planRoute.TimeWindowDto;
import ar.edu.utn.frba.dtos.planRoute.TruckDto;
import ar.edu.utn.frba.dtos.planRoute.WarehouseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PlanificacionRutasProgramadaService {

    private static final int TAMANIO_MAXIMO_LOTE = 100;

    private final PlanificacionDataProvider dataProvider;
    private final PlanificadorRutasClient planificadorRutasClient;
    private final WarehouseDto deposito;

    public PlanificacionRutasProgramadaService(
            PlanificacionDataProvider dataProvider,
            PlanificadorRutasClient planificadorRutasClient,
            @Value("${logistica.deposito.latitud:-34.603722}") Double depositoLatitud,
            @Value("${logistica.deposito.longitud:-58.381592}") Double depositoLongitud,
            @Value("${logistica.deposito.direccion:Deposito UTN Solidaria}") String depositoDireccion) {
        this.dataProvider = dataProvider;
        this.planificadorRutasClient = planificadorRutasClient;
        this.deposito = new WarehouseDto(depositoLatitud, depositoLongitud, depositoDireccion);
    }

    @Scheduled(cron = "${logistica.planificacion.cron:0 0 2 * * *}")
    public void planificarRutasDelDiaSiguiente() {
        List<DeliveryDto> entregas = dataProvider.obtenerDonacionesAsignadasParaPlanificar();
        List<TruckDto> camiones = dataProvider.obtenerCamionesDisponibles();

        if (entregas.isEmpty() || camiones.isEmpty()) {
            return;
        }

        for (List<DeliveryDto> lote : partirEnLotes(entregas, TAMANIO_MAXIMO_LOTE)) {
            PlanRouteRequestDto request = new PlanRouteRequestDto(
                    generarRequestId(),
                    ventanaOperativaDiaSiguiente(),
                    deposito,
                    lote,
                    camiones
            );

            PlanRouteResponseDto response = planificadorRutasClient.solicitarPlanificacion(request);

            if (response == null) {
                throw new IllegalStateException("El planificador externo no devolvio respuesta para el lote " + request.requestId());
            }
        }
    }

    private TimeWindowDto ventanaOperativaDiaSiguiente() {
        LocalDate manana = LocalDate.now().plusDays(1);
        LocalDateTime inicio = manana.atTime(8, 0);
        LocalDateTime fin = manana.atTime(18, 0);
        return new TimeWindowDto(inicio.toString(), fin.toString());
    }

    private String generarRequestId() {
        return "planificacion-" + UUID.randomUUID();
    }

    private List<List<DeliveryDto>> partirEnLotes(List<DeliveryDto> entregas, int tamanioLote) {
        List<List<DeliveryDto>> lotes = new ArrayList<>();

        for (int inicio = 0; inicio < entregas.size(); inicio += tamanioLote) {
            int fin = Math.min(inicio + tamanioLote, entregas.size());
            lotes.add(entregas.subList(inicio, fin));
        }

        return lotes;
    }
}
