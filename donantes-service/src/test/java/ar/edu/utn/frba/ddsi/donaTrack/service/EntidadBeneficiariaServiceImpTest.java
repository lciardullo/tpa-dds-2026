package ar.edu.utn.frba.ddsi.donaTrack.service;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter;
import ar.edu.utn.frba.domain.asignacion.ResultadoAsignacion;
import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import ar.edu.utn.frba.domain.estadoDonaciones.Asignada;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.event.DonacionAsignadaPublisher;
import ar.edu.utn.frba.event.dto.DonanteDonacionAsignadaEvent;
import ar.edu.utn.frba.event.dto.EntidadDonacionAsignadaEvent;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.service.entidadService.imp.EntidadBeneficiariaServiceImp;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntidadBeneficiariaServiceImpTest {

    @Test
    void deberiaAsignarDonacionSoloSiLaEntidadFormaParteDelRanking() {
        EntidadBeneficiariaRepository entidadRepository = mock(EntidadBeneficiariaRepository.class);
        DonacionRepository donacionRepository = mock(DonacionRepository.class);
        DonanteRepository donanteRepository = mock(DonanteRepository.class);
        DonacionAsignadaPublisher publisher = mock(DonacionAsignadaPublisher.class);
        IncentivosAdapter incentivosAdapter = mock(IncentivosAdapter.class);
        EntidadBeneficiariaServiceImp service = new EntidadBeneficiariaServiceImp(
                entidadRepository, donacionRepository, donanteRepository, publisher, incentivosAdapter, mock(ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class)
        );

        EntidadBeneficiaria entidad = crearEntidad(10L, "Fundacion Abrigo");
        UUID donanteId = UUID.randomUUID();
        DonacionSegmentada donacion = crearDonacionSegmentadaEnDeposito(30L, donanteId);
        donacion.setListaCandidatos(List.of(new ResultadoAsignacion(entidad, java.math.BigDecimal.TEN)));
        Donante donante = new Donante("Juan Perez", new MedioContacto(TipoMedio.EMAIL, "juan@test.com"));
        donante.setId(donanteId);

        when(entidadRepository.findById(10L)).thenReturn(Optional.of(entidad));
        when(donacionRepository.findSegmentadaParaActualizar(30L)).thenReturn(Optional.of(donacion));
        when(donanteRepository.findById(donanteId)).thenReturn(Optional.of(donante));
        when(entidadRepository.save(any())).thenReturn(entidad);

        service.asignarDonacion(10L, 30L, 40L);

        assertInstanceOf(Asignada.class, donacion.getEstadoActual());
        assertNotNull(donacion.getFechaAsignacion());
        assertEquals(1, entidad.getDonacionesAsignadas().size());
        assertEquals(30L, entidad.getDonacionesAsignadas().getFirst().getId());
        verify(donacionRepository).saveSegmentadaIndividual(donacion);
        verify(entidadRepository).save(entidad);
        verify(publisher).publicarAsignacionAEntidad(any(EntidadDonacionAsignadaEvent.class));
        verify(publisher).publicarAvisoADonante(any(DonanteDonacionAsignadaEvent.class));
        verify(incentivosAdapter).procesarDonacion(any(), any(), any(), eq("Vestimenta"), anyInt(), any(), any(), any());
    }

    @Test
    void noDeberiaAsignarDonacionSiLaEntidadNoFormaParteDelRanking() {
        EntidadBeneficiariaRepository entidadRepository = mock(EntidadBeneficiariaRepository.class);
        DonacionRepository donacionRepository = mock(DonacionRepository.class);
        DonanteRepository donanteRepository = mock(DonanteRepository.class);
        DonacionAsignadaPublisher publisher = mock(DonacionAsignadaPublisher.class);
        IncentivosAdapter incentivosAdapter = mock(IncentivosAdapter.class);
        EntidadBeneficiariaServiceImp service = new EntidadBeneficiariaServiceImp(
                entidadRepository, donacionRepository, donanteRepository, publisher, incentivosAdapter, mock(ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class)
        );

        EntidadBeneficiaria entidadSeleccionada = crearEntidad(10L, "Fundacion Abrigo");
        EntidadBeneficiaria otraEntidad = crearEntidad(11L, "Banco de Alimentos");
        UUID donanteId = UUID.randomUUID();
        DonacionSegmentada donacion = crearDonacionSegmentadaEnDeposito(30L, donanteId);
        donacion.setListaCandidatos(List.of(new ResultadoAsignacion(otraEntidad, java.math.BigDecimal.TEN)));
        Donante donante = new Donante("Juan Perez", new MedioContacto(TipoMedio.EMAIL, "juan@test.com"));
        donante.setId(donanteId);

        when(entidadRepository.findById(10L)).thenReturn(Optional.of(entidadSeleccionada));
        when(donacionRepository.findSegmentadaParaActualizar(30L)).thenReturn(Optional.of(donacion));
        when(donanteRepository.findById(donanteId)).thenReturn(Optional.of(donante));

        assertThrows(BusinessException.class, () -> service.asignarDonacion(10L, 30L, 40L));
        assertInstanceOf(EnDeposito.class, donacion.getEstadoActual());
        verify(donacionRepository, never()).saveSegmentadaIndividual(any());
        verify(entidadRepository, never()).save(any());
        verify(publisher, never()).publicarAsignacionAEntidad(any());
        verify(publisher, never()).publicarAvisoADonante(any());
        verify(incentivosAdapter, never()).procesarDonacion(any(), any(), any(), any(), anyInt(), any(), any(), any());
    }

    private EntidadBeneficiaria crearEntidad(Long id, String razonSocial) {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria(
                razonSocial,
                new Direccion("Calle 123", "10", "CABA", "Buenos Aires"),
                new MedioContacto(TipoMedio.TELEFONO, "1133445566")
        );
        entidad.setId(id);
        entidad.agregarEmails(new MedioContacto(TipoMedio.EMAIL, razonSocial.replace(" ", "").toLowerCase() + "@test.com"));
        return entidad;
    }

    private DonacionSegmentada crearDonacionSegmentadaEnDeposito(Long id, UUID donanteId) {
        SubCategoria subCategoria = new Categoria("Vestimenta", false, false).agregarSubCategoria("Abrigo");
        BienDonado bienDonado = new BienDonado("Campera", 2.0, "foto", null, null, UnidadMedida.KG, subCategoria);
        Donante donante = new Donante("Juan Perez", new MedioContacto(TipoMedio.EMAIL, "juan@test.com"));
        donante.setId(donanteId);
        Donacion donacion = new Donacion(donante, "Donacion de abrigo");
        donacion.setId(id);
        donacion.agregarBien(bienDonado);
        DonacionSegmentada segmentada = new DonacionSegmentada(List.of(bienDonado), donacion);
        segmentada.setId(id);
        return segmentada;
    }
}
