package ar.edu.utn.frba.service.asignacionDeDonacionesService.imp;

import ar.edu.utn.frba.domain.asignacion.SelectorDeAsignaciones;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;

import ar.edu.utn.frba.service.asignacionDeDonacionesService.interfaces.AsignacionDeDonacionesService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class AsignacionDeDonacionesServiceImp implements AsignacionDeDonacionesService {

    private final DonacionRepository donacionRepository;
    private final EntidadBeneficiariaRepository entidadRepository;
    private final SelectorDeAsignaciones selectorDeAsignaciones;

    public AsignacionDeDonacionesServiceImp(DonacionRepository donacionRepository, EntidadBeneficiariaRepository entidadRepository, SelectorDeAsignaciones selectorDeAsignaciones) {
        this.donacionRepository = donacionRepository;
        this.entidadRepository = entidadRepository;
        this.selectorDeAsignaciones = selectorDeAsignaciones;
    }

    @Override
    public List<EntidadBeneficiaria> obtenerRankingDeAsignacion(DonacionSegmentada donacion) {
        if (donacion.getEstadoActual().getClass().equals(new EnDeposito())){
            throw new BusinessException("La donación debe estar en deposito para generar ranking. " + "Estado actual: " + donacion.getEstadoActual());
        }
        List<EntidadBeneficiaria> todasLasEntidades = entidadRepository.findAll();
        return selectorDeAsignaciones.buscarCandidatos(donacion, todasLasEntidades);

        }



    @Override
      // se realiza todos los dias a las 2 am
    public void obtenerCandidatosNocturno() {
        List<DonacionSegmentada> donacionesPendientes = donacionRepository.buscarPorEstado(new EnDeposito());

        List<EntidadBeneficiaria> todasLasEntidades = entidadRepository.findAll();

        for (DonacionSegmentada donacion : donacionesPendientes) {
            List<EntidadBeneficiaria> candidados = selectorDeAsignaciones.buscarCandidatos(donacion, todasLasEntidades);
            donacion.setListaCandidatos(candidados);
            donacionRepository.save(donacion);
        }
    }

}
