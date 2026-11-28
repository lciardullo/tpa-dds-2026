package ar.edu.utn.frba.ddsi.donaTrack.service;

import ar.edu.utn.frba.domain.asignacion.AlgoritmoCompatibilidadSemantica;
import ar.edu.utn.frba.domain.asignacion.AlgoritmoPrioridadSubAtendidos;
import ar.edu.utn.frba.domain.asignacion.SelectorDeAsignaciones;
import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.NecesidadExtraordinaria;
import ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.dtos.asignacion.RankingAsignacionResponse;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.service.asignacionDeDonacionesService.imp.AsignacionDeDonacionesServiceImp;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AsignacionDeDonacionesServiceImpTest {

    @Test
    void deberiaDevolverAmbasEjecucionesYCoincidenciasCuandoSeEjecutanTodosLosAlgoritmos() {
        DonacionRepository donacionRepository = mock(DonacionRepository.class);
        EntidadBeneficiariaRepository entidadRepository = mock(EntidadBeneficiariaRepository.class);
        SelectorDeAsignaciones selector = new SelectorDeAsignaciones(List.of(
                new AlgoritmoCompatibilidadSemantica(),
                new AlgoritmoPrioridadSubAtendidos()
        ));
        AsignacionDeDonacionesServiceImp service = new AsignacionDeDonacionesServiceImp(
                donacionRepository, entidadRepository, selector
        );

        SubCategoria subCategoriaAbrigo = new Categoria("Vestimenta", true, false).agregarSubCategoria("Abrigo");
        EntidadBeneficiaria entidadCoincidente = crearEntidad(1L, "Fundacion Abrigo");
        entidadCoincidente.agregarNecesidadesExtraordinarias(new NecesidadExtraordinaria(
                subCategoriaAbrigo, "Camperas", 10.0
        ));
        EntidadBeneficiaria entidadSoloPrioridad = crearEntidad(2L, "Banco de Alimentos");

        DonacionSegmentada donacion = crearDonacionSegmentadaEnDeposito(30L, subCategoriaAbrigo);

        when(donacionRepository.findSegmentadaById(30L)).thenReturn(Optional.of(donacion));
        when(entidadRepository.findAll()).thenReturn(List.of(entidadCoincidente, entidadSoloPrioridad));

        RankingAsignacionResponse response = service.obtenerRankingDeAsignacion(30L, TipoAlgoritmoAsignacion.TODOS);

        assertEquals(TipoAlgoritmoAsignacion.TODOS, response.algoritmoSolicitado());
        assertEquals(1, response.compatibilidadSemantica().size());
        assertEquals(1, response.prioridadSubAtendidos().size());
        assertEquals(1, response.coincidencias().size());
        assertEquals(1, response.candidatosParaSeleccionFinal().size());
        assertEquals(1L, response.candidatosParaSeleccionFinal().getFirst().entidad().id());
        assertTrue(donacion.getListaCandidatos().stream().allMatch(candidato -> candidato.getEntidad().getId().equals(1L)));
        verify(donacionRepository).saveSegmentadaIndividual(donacion);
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

    private DonacionSegmentada crearDonacionSegmentadaEnDeposito(Long id, SubCategoria subCategoria) {
        BienDonado bienDonado = new BienDonado("Campera", 2.0, "foto", null, Estado.USADO, UnidadMedida.UNIDAD, subCategoria);
        Donante donante = new Donante("Juan Perez", new MedioContacto(TipoMedio.EMAIL, "juan@test.com"));
        donante.setId(UUID.randomUUID());
        Donacion donacion = new Donacion(donante, "Donacion de abrigo");
        donacion.setId(id);
        donacion.agregarBien(bienDonado);
        DonacionSegmentada segmentada = new DonacionSegmentada(List.of(bienDonado), donacion);
        segmentada.setId(id);
        return segmentada;
    }
}
