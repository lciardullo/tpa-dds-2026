package ar.edu.utn.frba.service.perfil.imp;

import ar.edu.utn.frba.client.notificacion.NotificacionClient;
import ar.edu.utn.frba.client.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.service.perfil.DonanteService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class DonanteServiceImpl implements DonanteService {

    private final DonanteRepository repository;
    private final NotificacionClient notificacionClient;

    public DonanteServiceImpl(
            DonanteRepository repository,
            NotificacionClient notificacionClient
    ) {
        this.repository = repository;
        this.notificacionClient = notificacionClient;
    }

    @Async
    @Override
    public void procesarDonacion(DonacionProcesada donacion) {

        Donante perfil =
                repository.findById(
                        donacion.getDonanteId()
                ).orElse(new Donante());

        if (perfil.getDonanteId() == null) {
            perfil.setDonanteId(donacion.getDonanteId());
        }

        perfil.actualizarAnalitica(donacion);

        repository.save(perfil);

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

    @Override
    public boolean actualizarCategoria(Donante donante){
        boolean categoriaActualizada =
                donante.actualizarCategoria();
        repository.delete(donante);
        repository.save(donante);

        if (categoriaActualizada) {
            notificacionClient.crearNotificacion(
                    toNotificationRequest(donante)
            );
        }

        return categoriaActualizada;
    }
    @Override
    public void verificarMisionesCompletadas(Donante donante){
        donante.verificarMisionesCompletadas();
        repository.delete(donante);
        repository.save(donante);
    }

    @Override
    public void sincronizarPerfil(Long donanteId, String nombre, TipoDonante tipoDonante, MedioContacto medioPreferido) {
        Donante perfil = repository.findById(donanteId).orElse(new Donante());

        perfil.setDonanteId(donanteId);
        perfil.setNombre(nombre);
        perfil.setTipoDonante(tipoDonante);
        perfil.setMedioPreferido(medioPreferido);

        if (perfil.getCategoriaActual() == null) {
            perfil.setCategoriaActual(CategoriaDonante.COLABORADOR);
        }
        if (perfil.getImpactoAcumulado() == null) {
            perfil.setImpactoAcumulado(BigDecimal.ZERO);
        }

        repository.save(perfil);
    }

    private NotificationCreateRequest
    toNotificationRequest(Donante donante) {

        MedioContacto medioContacto =
                getMedioContactoNotificacion(donante);

        return new NotificationCreateRequest(
                obtenerIdExterno(donante).toString(),
                donante.getNombre(),
                medioContacto,
                "DONANTE_CAMBIO_CATEGORIA"
        );
    }

    private MedioContacto
    getMedioContactoNotificacion(Donante donante) {

        if (donante.getMedioPreferido() != null) {
            return donante.getMedioPreferido();
        }

        throw new BusinessException(
                "El donante no tiene un medio de contacto para notificaciones"
        );
    }

    private Long obtenerIdExterno(Donante donante) {
        return donante.getDonanteId() != null ? donante.getDonanteId() : donante.getId();
    }
}
