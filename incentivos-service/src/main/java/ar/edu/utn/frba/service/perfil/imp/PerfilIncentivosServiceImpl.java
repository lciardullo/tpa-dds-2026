package ar.edu.utn.frba.service.perfil.impl;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.PerfilIncentivosDonante;
import ar.edu.utn.frba.service.perfil.PerfilIncentivosService;
import org.springframework.stereotype.Service;

@Service
public class PerfilIncentivosServiceImpl
        implements PerfilIncentivosService {

    @Override
    public void procesarDonacion(
            DonacionProcesada donacion
    ) {

        PerfilIncentivosDonante perfil =
                new PerfilIncentivosDonante();

        perfil.actualizarAnalitica(donacion);

        System.out.println(
                "Analitica actualizada correctamente"
        );
    }
}