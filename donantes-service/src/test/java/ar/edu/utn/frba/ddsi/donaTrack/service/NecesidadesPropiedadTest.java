package ar.edu.utn.frba.ddsi.donaTrack.service;

import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadExtraoridinariaRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadRecurrenteRepository;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import ar.edu.utn.frba.service.entidadService.imp.NecesidadExtraordinariaServiceImp;
import ar.edu.utn.frba.service.entidadService.imp.NecesidadRecurrenteServiceImp;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NecesidadesPropiedadTest {
    private final EntidadBeneficiariaService entidades = mock(EntidadBeneficiariaService.class);
    private final CategoriaService categorias = mock(CategoriaService.class);

    private Necesidad necesidad(TipoNecesidad tipo, Long entidadId) {
        SubCategoria subcategoria = mock(SubCategoria.class);
        when(subcategoria.getCategoria()).thenReturn(mock(Categoria.class));
        Necesidad necesidad = new Necesidad(tipo, subcategoria, "Abrigos", 5.0,
                tipo == TipoNecesidad.RECURRENTE ? Frecuencia.MENSUAL : null);
        if (entidadId != null) {
            EntidadBeneficiaria entidad = mock(EntidadBeneficiaria.class);
            when(entidad.getId()).thenReturn(entidadId);
            necesidad.asociarAEntidad(entidad);
        }
        return necesidad;
    }

    @Test void extraordinariasInformanLaEntidadPersistida() {
        var repositorio = mock(NecesidadExtraoridinariaRepository.class);
        var necesidades = List.of(
                necesidad(TipoNecesidad.EXTRAORDINARIA, 7L),
                necesidad(TipoNecesidad.EXTRAORDINARIA, 8L),
                necesidad(TipoNecesidad.EXTRAORDINARIA, null));
        when(repositorio.findAll()).thenReturn(necesidades);
        var servicio = new NecesidadExtraordinariaServiceImp(repositorio, entidades, categorias);

        var respuestas = servicio.findAll();

        assertEquals(7L, respuestas.get(0).idEntidadBeneficiaria());
        assertEquals(8L, respuestas.get(1).idEntidadBeneficiaria());
        assertNull(respuestas.get(2).idEntidadBeneficiaria());
    }

    @Test void recurrentesInformanLaEntidadPersistida() {
        var repositorio = mock(NecesidadRecurrenteRepository.class);
        var necesidades = List.of(
                necesidad(TipoNecesidad.RECURRENTE, 7L),
                necesidad(TipoNecesidad.RECURRENTE, 8L),
                necesidad(TipoNecesidad.RECURRENTE, null));
        when(repositorio.findAll()).thenReturn(necesidades);
        var servicio = new NecesidadRecurrenteServiceImp(repositorio, entidades, categorias);

        var respuestas = servicio.findAll();

        assertEquals(7L, respuestas.get(0).idEntidadBeneficiaria());
        assertEquals(8L, respuestas.get(1).idEntidadBeneficiaria());
        assertNull(respuestas.get(2).idEntidadBeneficiaria());
    }
}
