package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DonantePersonaDTO;
import ar.edu.utn.frba.frontend.dto.CategoriaDTO;
import ar.edu.utn.frba.frontend.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.frontend.dto.DonacionCreateDTO;
import ar.edu.utn.frba.frontend.dto.DonacionDTO;
import ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO;
import ar.edu.utn.frba.frontend.dto.RankingAsignacionDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaCreateDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaJuridicaCreateDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaJuridicaDTO;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaCreateDTO;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.frontend.dto.NecesidadDTO;
import ar.edu.utn.frba.frontend.dto.NecesidadExtraordinariaCreateDTO;
import ar.edu.utn.frba.frontend.dto.NecesidadRecurrenteCreateDTO;
import ar.edu.utn.frba.frontend.dto.RubroDTO;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonantesApiService {
    public record PerfilPortal(String id, String nombre, String email, String documento, String telefono) {}

    public PerfilPortal perfilPortal(String recurso, String email) {
        return apiCaller.postInterno(donantesServiceUrl + "/api/v1/perfiles-portal/" + recurso,
                java.util.Map.of("email", email), PerfilPortal.class);
    }

    public <T> ar.edu.utn.frba.frontend.dto.Pagina<T> directorio(String recurso, String buscar, int pagina, Class<T> tipo) {
        return apiCaller.getPagina(WebApiCallerService.pagina(donantesServiceUrl + "/api/v1/directorios/" + recurso,
                pagina, ar.edu.utn.frba.frontend.dto.Pagina.TAMANIO).queryParam("buscar", "{buscar}")
                .encode().buildAndExpand(buscar).toUri(), tipo);
    }

    public ImportacionResultado importarDonante(ImportacionFila fila) {
        var respuesta = apiCaller.post(donantesServiceUrl + "/api/v1/donantes/importacion", fila, ImportacionResultado.class);
        if (respuesta == null) throw new IllegalStateException("Donantes no confirmó la fila.");
        return respuesta;
    }

    public record ImportacionFila(String tipoPersona, String tipoDoc, String documento, String nombre, String email, String telefono) {}
    public record ImportacionResultado(java.util.UUID donanteId, boolean creado) {}
    public record ImportacionLoteResultado(String email, java.util.UUID donanteId, boolean creado, String error) {}

    public List<ImportacionLoteResultado> importarLote(List<ImportacionFila> filas) {
        var resultado = apiCaller.post(donantesServiceUrl + "/api/v1/donantes/importacion/lote", filas,
                ImportacionLoteResultado[].class, java.time.Duration.ofSeconds(60));
        if (resultado == null) throw new IllegalStateException("Donantes no confirmó el lote.");
        return List.of(resultado);
    }

    public void enviarBienvenida(String email, String password) {
        apiCaller.post(donantesServiceUrl + "/api/v1/donantes/bienvenida", new Bienvenida(email, password), Void.class);
    }
    private record Bienvenida(String email, String password) {
        @Override public String toString() { return "Bienvenida[protegida]"; }
    }

    public List<DonacionSegmentadaDTO> obtenerDonacionesSegmentadas() {
        var response = apiCaller.getList(donantesServiceUrl + "/api/v1/donaciones/segmentadas",
                DonacionSegmentadaDTO.class);
        return response == null ? List.of() : response;
    }

    public ar.edu.utn.frba.frontend.dto.Pagina<DonacionSegmentadaDTO> donacionesPagina(
            java.util.UUID donante, Long entidad, String buscar, String estado, String categoria,
            List<String> subcategorias, int pagina) {
        var url = WebApiCallerService.pagina(donantesServiceUrl + "/api/v1/donaciones/segmentadas/pagina",
                pagina, ar.edu.utn.frba.frontend.dto.Pagina.TAMANIO);
        var parametros = new java.util.LinkedHashMap<String, Object>();
        if (donante != null) url.queryParam("donanteId", donante);
        if (entidad != null) url.queryParam("entidadId", entidad);
        if (buscar != null && !buscar.isBlank()) {
            url.queryParam("buscar", "{buscar}");
            parametros.put("buscar", buscar);
        }
        if (estado != null && !estado.isBlank()) {
            url.queryParam("estado", "{estado}");
            parametros.put("estado", estado);
        }
        if (categoria != null && !categoria.isBlank()) {
            url.queryParam("categoria", "{categoria}");
            parametros.put("categoria", categoria);
        }
        for (String subcategoria : subcategorias) {
            String clave = "subcategoria" + parametros.size();
            url.queryParam("subcategoria", "{" + clave + "}");
            parametros.put(clave, subcategoria);
        }
        return apiCaller.getPagina(url.encode().buildAndExpand(parametros).toUri(), DonacionSegmentadaDTO.class);
    }

    public RankingAsignacionDTO rankingAsignacion(Long id) {
        return apiCaller.postSinBody(donantesServiceUrl + "/api/v1/asignaciones/donaciones-segmentadas/"
                + id + "/ranking?algoritmo=TODOS", RankingAsignacionDTO.class);
    }

    public void asignarDonacion(Long id, Long entidadId, Long necesidadId) {
        apiCaller.postSinBody(donantesServiceUrl + "/api/v1/entidades-beneficiarias/" + entidadId
                + "/donaciones-segmentadas/" + id + "?necesidadId=" + necesidadId, Void.class);
    }

    public void marcarDonacionVencida(Long id) {
        apiCaller.patchSinBody(donantesServiceUrl + "/api/v1/donaciones/segmentadas/" + id + "/vencida", Void.class);
    }

    public void actualizarFotoDonacion(Long id, String fotoUrl) {
        apiCaller.patch(donantesServiceUrl + "/api/v1/donaciones/segmentadas/" + id + "/foto", java.util.Map.of("fotoUrl", fotoUrl), Void.class);
    }

    private final WebApiCallerService apiCaller;
    private final String donantesServiceUrl;

    public DonantesApiService(
            WebApiCallerService apiCaller,
            @Value("${services.donantes.base-url}") String donantesServiceUrl) {
        this.apiCaller = apiCaller;
        this.donantesServiceUrl = donantesServiceUrl;
    }

    public List<ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonanteOpcion> buscarDonantes(String consulta) {
        String filtro = java.net.URLEncoder.encode(consulta, java.nio.charset.StandardCharsets.UTF_8);
        var respuesta = apiCaller.getList(java.net.URI.create(donantesServiceUrl + "/api/v1/donantes/busqueda?consulta=" + filtro),
                ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonanteOpcion.class);
        return respuesta == null ? List.of() : respuesta;
    }

    public ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonanteOpcion obtenerOpcionDonante(java.util.UUID id) {
        return apiCaller.get(donantesServiceUrl + "/api/v1/donantes/busqueda/" + id,
                ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonanteOpcion.class);
    }

    public List<DonantePersonaDTO> obtenerPersonas() {
        List<DonantePersonaDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/donantes/personas",
                DonantePersonaDTO.class
        );
        return response != null ? response : List.of();
    }

    public List<EntidadBeneficiariaDTO> obtenerEntidadesBeneficiarias() {
        List<EntidadBeneficiariaDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/entidades-beneficiarias",
                EntidadBeneficiariaDTO.class
        );
        return response != null ? response : List.of();
    }

    public List<DonacionDTO> obtenerDonaciones() {
        List<DonacionDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/donaciones",
                DonacionDTO.class
        );
        return response != null ? response : List.of();
    }

    public List<DonacionAsignadaDTO> obtenerDonacionesAsignadas() {
        List<DonacionAsignadaDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/donaciones/segmentadas/asignadas",
                DonacionAsignadaDTO.class
        );
        return response != null ? response : List.of();
    }

    public List<CategoriaDTO> obtenerCategorias() {
        List<CategoriaDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/categorias",
                CategoriaDTO.class
        );
        return response != null ? response : List.of();
    }

    public void crearDonacion(DonacionCreateDTO request) {
        apiCaller.post(donantesServiceUrl + "/api/v1/donaciones", request, Void.class);
    }

    public record CategoriaCreate(String nombre, boolean requiereEstado, boolean requiereFechaVencimiento) { }

    public void crearCategoria(String nombre, boolean requiereEstado, boolean requiereFechaVencimiento) {
        apiCaller.post(donantesServiceUrl + "/api/v1/categorias",
                new CategoriaCreate(nombre, requiereEstado, requiereFechaVencimiento), Void.class);
    }

    public void crearSubCategoria(Long categoriaId, String nombre) {
        apiCaller.post(donantesServiceUrl + "/api/v1/categorias/" + categoriaId + "/subcategorias",
                java.util.Map.of("nombre", nombre), Void.class);
    }

    public void crearRubro(String nombre) {
        apiCaller.post(donantesServiceUrl + "/api/v1/rubros", java.util.Map.of("nombreRubro", nombre), Void.class);
    }

    public List<NecesidadDTO> obtenerNecesidadesExtraordinarias() {
        List<NecesidadDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/necesidades/extraordinarias", NecesidadDTO.class);
        return response != null ? response : List.of();
    }

    public List<NecesidadDTO> obtenerNecesidadesRecurrentes() {
        List<NecesidadDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/necesidades/recurrentes", NecesidadDTO.class);
        return response != null ? response : List.of();
    }

    public void crearNecesidadExtraordinaria(NecesidadExtraordinariaCreateDTO request) {
        apiCaller.postDelPortal(donantesServiceUrl + "/api/v1/necesidades/extraordinarias", request, Void.class);
    }

    public void crearNecesidadRecurrente(NecesidadRecurrenteCreateDTO request) {
        apiCaller.postDelPortal(donantesServiceUrl + "/api/v1/necesidades/recurrentes", request, Void.class);
    }

    public void eliminarNecesidad(Long entidadId, Long necesidadId) {
        apiCaller.deleteDeEntidad(donantesServiceUrl + "/api/v1/entidades-beneficiarias/"
                + entidadId + "/necesidades/" + necesidadId);
    }

    public List<RubroDTO> obtenerRubros() {
        List<RubroDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/rubros",
                RubroDTO.class
        );
        return response != null ? response : List.of();
    }

    public void crearPersona(DonantePersonaCreateDTO request) {
        apiCaller.post(donantesServiceUrl + "/api/v1/donantes/personas", request, Void.class);
    }

    public void crearPersonaJuridica(DonantePersonaJuridicaCreateDTO request) {
        apiCaller.post(donantesServiceUrl + "/api/v1/donantes/personas-juridicas", request, Void.class);
    }

    public EntidadBeneficiariaDTO crearEntidadBeneficiaria(EntidadBeneficiariaCreateDTO request) {
        return apiCaller.post(donantesServiceUrl + "/api/v1/entidades-beneficiarias", request, EntidadBeneficiariaDTO.class);
    }

    public void enviarBienvenidaEntidad(Long entidadId, String email) {
        apiCaller.post(donantesServiceUrl + "/api/v1/entidades-beneficiarias/" + entidadId + "/bienvenida",
                java.util.Map.of("email", email), Void.class);
    }

    public List<DonantePersonaJuridicaDTO> obtenerPersonasJuridicas() {
        List<DonantePersonaJuridicaDTO> response = apiCaller.getList(
                donantesServiceUrl + "/api/v1/donantes/personas-juridicas",
                DonantePersonaJuridicaDTO.class
        );
        return response != null ? response : List.of();
    }
}
