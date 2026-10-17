package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.services.internal.Intento;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.geo.GeocodificadorDireccion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

// Arma los datos públicos de la landing consumiendo los microservicios.
// Si un servicio no responde, la landing igual se muestra (con "-" o listas vacías).
@Service
public class LandingApiService {

    private static final String SIN_DATO = "-";
    private static final int CANTIDAD_DESTACADAS = 4;
    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter FECHA_COMPLETA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final WebApiCallerService api;
    private final String donantesUrl;
    private final String logisticaUrl;
    private final GeocodificadorDireccion geocodificador;

    public LandingApiService(WebApiCallerService api,
                             @Value("${services.donantes.base-url}") String donantesUrl,
                             @Value("${services.logistica.base-url}") String logisticaUrl,
                             GeocodificadorDireccion geocodificador) {
        this.api = api;
        this.donantesUrl = donantesUrl;
        this.logisticaUrl = logisticaUrl;
        this.geocodificador = geocodificador;
    }

    // Entregas con estado ENTREGADA, de la más reciente a la más antigua.
    public List<EntregaPublicaDTO> obtenerEntregasPublicas() {
        List<EntregaDTO> entregas = Intento.de("entregas públicas",
                () -> api.getListInterno(logisticaUrl + "/api/v1/entregas", EntregaDTO.class), List.<EntregaDTO>of());
        LocalDate hoy = LocalDate.now();

        List<EntregaDTO> entregadas = entregas.stream()
                .filter(e -> "ENTREGADA".equals(e.estado()))
                .sorted(Comparator.comparing(EntregaDTO::fechaEntrega, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        if (entregadas.isEmpty()) return List.of();
        Map<Long, DireccionDTO> direcciones = new HashMap<>();
        for (var entidad : Intento.de("direcciones de entidades",
                () -> api.getListInterno(donantesUrl + "/api/v1/entidades-beneficiarias", EntidadBeneficiariaDTO.class),
                List.<EntidadBeneficiariaDTO>of())) {
            if (entidad.id() != null && entidad.direccion() != null) direcciones.put(entidad.id(), entidad.direccion());
        }
        return entregadas.stream()
                .map(e -> aEntregaPublica(e, direcciones, hoy))
                .toList();
    }

    public List<EntregaPublicaDTO> destacadas(List<EntregaPublicaDTO> entregas) {
        return entregas.stream().filter(e -> "ultimo-mes".equals(e.periodo()))
                .limit(CANTIDAD_DESTACADAS).toList();
    }

    // No hay un endpoint de estadísticas: se cuentan los listados existentes.
    public LandingStatsDTO obtenerEstadisticas(List<EntregaPublicaDTO> entregasPublicas) {
        String entidades = contar("entidades", () -> api.getListInterno(
                donantesUrl + "/api/v1/entidades-beneficiarias", EntidadBeneficiariaDTO.class).size());
        String camiones = contar("camiones", () -> api.getListInterno(
                logisticaUrl + "/api/v1/camiones", CamionDTO.class).size());
        String donantes = contar("donantes", () ->
                api.getListInterno(donantesUrl + "/api/v1/donantes/personas", DonantePersonaDTO.class).size()
                + api.getListInterno(donantesUrl + "/api/v1/donantes/personas-juridicas", DonantePersonaJuridicaDTO.class).size());
        return new LandingStatsDTO(formatear(entregasPublicas.size()), entidades, donantes, camiones);
    }

    // JSON para embeber en un <script type="application/json">: se escapa "<" para que un texto
    // que venga del back no pueda cerrar la etiqueta script.
    public String aJsonSeguro(Object datos) {
        return jsonMapper.writeValueAsString(datos).replace("<", "\\u003c");
    }

    private EntregaPublicaDTO aEntregaPublica(EntregaDTO entrega, Map<Long, DireccionDTO> direcciones, LocalDate hoy) {
        String entidad = entrega.entidadBeneficiaria() != null && entrega.entidadBeneficiaria().razonSocial() != null
                ? entrega.entidadBeneficiaria().razonSocial() : "Entidad beneficiaria";
        String descripcion = entrega.donacion() != null && entrega.donacion().descripcion() != null
                ? entrega.donacion().descripcion() : "Donación";
        String donante = entrega.donacion() != null && entrega.donacion().donante() != null
                && entrega.donacion().donante().razonSocial() != null
                ? entrega.donacion().donante().razonSocial() : "Donante anónimo";

        LocalDateTime fecha = entrega.fechaEntrega();
        var beneficiaria = entrega.entidadBeneficiaria();
        DireccionDTO direccion = beneficiaria == null ? null
                : direcciones.getOrDefault(beneficiaria.id(), beneficiaria.direccion());
        var coordenada = geocodificador.ubicar(direccion);

        // TODO: el back no expone categoría por entrega, por eso va null (el filtro de categoría no aplica).
        return new EntregaPublicaDTO(
                entidad,
                descripcion,
                donante,
                fecha != null ? fecha.format(FECHA_COMPLETA) : SIN_DATO,
                fecha != null ? fecha.format(FECHA_CORTA) : SIN_DATO,
                periodoDe(fecha, hoy),
                null,
                coordenada.map(GeocodificadorDireccion.Coordenadas::latitud).orElse(null),
                coordenada.map(GeocodificadorDireccion.Coordenadas::longitud).orElse(null),
                entrega.fotosPublicas() && entrega.fotos() != null && !entrega.fotos().isEmpty() ? entrega.fotos().getFirst() : null);
    }

    private String periodoDe(LocalDateTime fecha, LocalDate hoy) {
        if (fecha == null) return "todo";
        LocalDate dia = fecha.toLocalDate();
        if (!dia.isBefore(hoy.minusMonths(1))) return "ultimo-mes";
        if (!dia.isBefore(hoy.minusMonths(3))) return "tres-meses";
        return "todo";
    }

    private String contar(String recurso, Supplier<Integer> conteo) {
        Integer cantidad = Intento.de(recurso, conteo, null);
        return cantidad != null ? formatear(cantidad) : SIN_DATO;
    }

    private String formatear(int numero) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-AR")).format(numero);
    }
}
