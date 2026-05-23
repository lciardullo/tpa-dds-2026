package ar.edu.utn.frba.service.perfil.impl;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.PerfilIncentivosDonante;
import ar.edu.utn.frba.repository.PerfilIncentivosRepository;
import ar.edu.utn.frba.service.perfil.PerfilIncentivosService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class PerfilIncentivosServiceImpl
        implements PerfilIncentivosService {

    private final PerfilIncentivosRepository repository;

    public PerfilIncentivosServiceImpl(
            PerfilIncentivosRepository repository
    ) {
        this.repository = repository;
    }

    @Async
    @Override
    public void procesarDonacion(
            DonacionProcesada donacion
    ) {

        PerfilIncentivosDonante perfil =
                repository.buscarPorDonanteId(
                        donacion.getDonanteId()
                ).orElse(new PerfilIncentivosDonante());

        perfil.actualizarAnalitica(donacion);

        repository.guardar(perfil);

        System.out.println(
                "Analitica actualizada correctamente"
        );

        System.out.println(
                "Notificando mision cumplida..."
        );

        System.out.println(
                "Publicando insignia en red social..."
        );
    }
}