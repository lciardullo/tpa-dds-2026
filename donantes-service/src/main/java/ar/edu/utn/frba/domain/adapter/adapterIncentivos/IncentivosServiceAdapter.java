package ar.edu.utn.frba.domain.adapter.adapterIncentivos;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class IncentivosServiceAdapter implements IncentivosAdapter {

    private final IncentivosClient incentivosClient;

    public IncentivosServiceAdapter(IncentivosClient incentivosClient) {
        this.incentivosClient = incentivosClient;
    }

    @Override
    public void sincronizarDonante(UUID donanteId, String nombre, String tipoDonante, MedioContacto medioPreferido) {
        incentivosClient.sincronizarDonante(new DonantePerfilSyncRequest(
                donanteId,
                nombre,
                tipoDonante,
                medioPreferido
        ));
    }

    @Override
    public void procesarDonacion(Long donacionId,
                                 UUID donanteId,
                                 Long organizacionId,
                                 String categoriaDonacion,
                                 int cantidadBienes,
                                 BigDecimal valorEstimado,
                                 String estado,
                                 LocalDateTime fechaDonacion) {
        incentivosClient.procesarDonacion(new DonacionProcesadaRequest(
                donacionId,
                donanteId,
                organizacionId,
                categoriaDonacion,
                cantidadBienes,
                valorEstimado,
                estado,
                fechaDonacion
        ));
    }
}
