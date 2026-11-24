package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donacion.Segmentador;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import ar.edu.utn.frba.domain.estadoDonaciones.Asignada;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.repositories.categoria.CategoriaRepositoryImp;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donacion.imp.DonacionRepositoryImp;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.donante.imp.DonanteRepositoryImp;
import ar.edu.utn.frba.service.donacionService.imp.ConsultaDonacionesService;
import ar.edu.utn.frba.service.DirectoriosAdminService;
import ar.edu.utn.frba.service.PerfilesPortalService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.properties.hibernate.query.fail_on_pagination_over_collection_fetch=true"})
@Import({DonanteRepositoryImp.class, CategoriaRepositoryImp.class,
    DonacionRepositoryImp.class, ConsultaDonacionesService.class, DirectoriosAdminService.class,
    PerfilesPortalService.class})
class ConsultaDonacionesIntegrationTest {
  @Autowired DonanteRepository donantes;
  @Autowired CategoriaRepositoryImp categorias;
  @Autowired DonacionRepository donaciones;
  @Autowired ConsultaDonacionesService consultas;
  @Autowired DirectoriosAdminService directorios;
  @Autowired PerfilesPortalService perfiles;
  @Autowired EntityManager em;
  Donante propio;
  Donante otro;
  Long idPropio;
  Long idAjeno;

  @BeforeEach void preparar() {
    propio = donantes.save(new Donante("Propio", new MedioContacto(TipoMedio.EMAIL, "propio@example.invalid")));
    otro = donantes.save(new Donante("Otro", new MedioContacto(TipoMedio.EMAIL, "otro@example.invalid")));
    Categoria categoria = new Categoria("Alimentos", false, false);
    categoria.agregarSubCategoria("Conservas");
    categorias.save(categoria);
    idPropio = crear(propio, categoria).getId();
    idAjeno = crear(otro, categoria).getId();
    em.flush();
    em.clear();
  }

  private DonacionSegmentada crear(Donante donante, Categoria categoria) {
    Donacion donacion = new Donacion(donante, "Lote");
    donacion.agregarBien(new BienDonado("Conserva", BigDecimal.ONE, null, null, null,
        UnidadMedida.UNIDAD, categoria.getSubCategorias().getFirst()));
    donaciones.save(donacion);
    return donaciones.saveSegmentadas(donacion, Segmentador.segmentarDonacion(donacion)).getFirst();
  }

  @Test void usaElEmailDelJwtEIgnoraElDonanteSolicitado() {
    var resultado = consultas.listar(null, null, null, null, null, otro.getId().toString(),
        null, null, "PROPIO@example.invalid", true);
    assertThat(resultado).extracting(r -> r.id()).containsExactly(idPropio);
    assertThat(resultado.getFirst().historialEstados()).hasSize(1);
    assertThat(consultas.obtener(idPropio, "propio@example.invalid", true)).isNotNull();
    assertThat(consultas.obtener(idAjeno, "propio@example.invalid", true)).isNull();
  }

  @Test void rechazaCuentasSinPerfilYSinConsultarTodasLasDonaciones() {
    assertThatThrownBy(() -> consultas.listar(null, null, null, null, null, null,
        null, null, "sin-perfil@example.invalid", true)).isInstanceOf(AccessDeniedException.class);
    assertThatThrownBy(() -> consultas.obtener(idPropio, "sin-perfil@example.invalid", true))
        .isInstanceOf(AccessDeniedException.class);
  }

  @Test void rechazaEmailsAmbiguos() {
    donantes.save(new Donante("Duplicado", new MedioContacto(TipoMedio.EMAIL, "propio@example.invalid")));
    assertThatThrownBy(() -> consultas.obtener(idPropio, "propio@example.invalid", true))
        .isInstanceOf(AccessDeniedException.class);
  }

  @Test void paginaEnLaBaseConOrdenEstableYPermiteFiltrarAlServicio() {
    var primera = consultas.listar(null, null, null, null, null, null, 0, 1, "servicio", false);
    var segunda = consultas.listar(null, null, null, null, null, null, 1, 1, "servicio", false);
    assertThat(primera).extracting(r -> r.id()).containsExactly(idPropio);
    assertThat(segunda).extracting(r -> r.id()).containsExactly(idAjeno);
    assertThat(consultas.listar(null, null, null, null, null, propio.getId().toString(),
        null, null, "servicio", false)).extracting(r -> r.id()).containsExactly(idPropio);
  }

  @Test void paginaDelPortalFiltraAntesDePaginarYRespetaElPropietario() {
    var primera = donaciones.paginaPortal(null, null, "En Depósito", "Alimentos", List.of("Conservas"),
        "%conserva%", org.springframework.data.domain.PageRequest.of(0, 1));
    assertThat(primera.getContent()).extracting(DonacionSegmentada::getId).containsExactly(idAjeno);
    assertThat(primera.hasNext()).isTrue();
    assertThat(primera.getTotalPages()).isEqualTo(2);
    var propia = donaciones.paginaPortal(propio.getId(), null, null, null, List.of(),
        "%%", org.springframework.data.domain.PageRequest.of(0, 1));
    assertThat(propia.getContent()).extracting(DonacionSegmentada::getId).containsExactly(idPropio);
    assertThat(propia.hasNext()).isFalse();
    assertThat(propia.getTotalElements()).isEqualTo(1);
  }

  @Test void directoriosPermitenPaginacionYBusquedaPorContacto() {
    var primera = directorios.donantes("", 0, 1);
    assertThat(primera.getContent()).extracting(DirectoriosAdminService.DonanteFila::nombre).containsExactly("Otro");
    assertThat(primera.hasNext()).isTrue();
    assertThat(primera.getTotalPages()).isEqualTo(2);
    var porEmail = directorios.donantes("propio@example", 0, 1);
    assertThat(porEmail.getTotalPages()).isEqualTo(1);
    assertThat(porEmail.getContent())
        .extracting(DirectoriosAdminService.DonanteFila::id).containsExactly(propio.getId());
    assertThat(directorios.entidades("", 0, 1).getContent()).isEmpty();
    assertThat(perfiles.donante("PROPIO@example.invalid").id()).isEqualTo(propio.getId().toString());
    assertThat(perfiles.entidad("sin-entidad@example.invalid")).isNull();
  }

  @Test void filtraPorEstadoActualCategoriaSubcategoriaYFechaDeCreacion() {
    var segmento = donaciones.findSegmentadaById(idPropio).orElseThrow();
    // Dos estados con la misma fecha: el ultimo id debe decidir el estado vigente.
    LocalDate dia = LocalDate.of(2026, 1, 15);
    segmento.transicionarA(new Asignada(), null);
    em.flush();
    em.createQuery("update HistorialDeEstado h set h.fechaHora = :fecha where h.donacionSegmentada.id = :id")
        .setParameter("fecha", dia.atTime(23, 59, 59)).setParameter("id", idPropio).executeUpdate();
    em.clear();
    var resultado = consultas.listar(" asignada ", " ALIMENTOS ", " conservas ",
        dia.toString(), dia.toString(), null, null, null, "admin", false);
    assertThat(resultado).extracting(r -> r.id()).containsExactly(idPropio);
    assertThat(consultas.listar("En Depósito", null, null, dia.toString(), dia.toString(),
        null, null, null, "admin", false)).isEmpty();
    assertThat(consultas.listar(null, null, null, dia.plusDays(1).toString(), null,
        propio.getId().toString(), null, null, "admin", false)).isEmpty();
    assertThat(consultas.listar(null, null, null, null, dia.minusDays(1).toString(),
        propio.getId().toString(), null, null, "admin", false)).isEmpty();
  }

  @Test void validaRangoYPaginacion() {
    for (int limite : List.of(0, 101)) {
      assertThatThrownBy(() -> consultas.listar(null, null, null, null, null, null,
          0, limite, "admin", false)).isInstanceOf(IllegalArgumentException.class);
    }
    assertThatThrownBy(() -> consultas.listar(null, null, null, null, null, null,
        -1, 50, "admin", false)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> consultas.listar(null, null, null, "2026-02-01", "2026-01-01", null,
        null, null, "admin", false)).isInstanceOf(IllegalArgumentException.class);
  }
}
