package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.dto.EntregaPublicaDTO;
import ar.edu.utn.frba.frontend.dto.LandingStatsDTO;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.IntStream;

// Arma los datos públicos de la landing consumiendo los microservicios.
// Si un servicio no responde, la landing igual se muestra (con "-" o listas vacías).
@Service
public class LandingApiService {

    private static final String SIN_DATO = "-";
    private static final int CANTIDAD_DESTACADAS = 4;
    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter FECHA_COMPLETA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // TODO: la EntregaResponse de logística no devuelve latitud/longitud (solo el request las tiene).
    //  Mientras tanto los pines del mapa se reparten sobre estas coordenadas de ejemplo.
    //  Cuando el back las exponga, usar las reales y borrar esta lista.
    private static final double[][] COORDENADAS_MOCK = {
            {-34.678, -58.575}, {-34.760, -58.650}, {-34.520, -58.680},
            {-34.660, -58.560}, {-34.618, -58.404}, {-34.590, -58.450}
    };

    private final DonantesApiService donantesApi;
    private final LogisticaApiService logisticaApi;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public LandingApiService(DonantesApiService donantesApi, LogisticaApiService logisticaApi) {
        this.donantesApi = donantesApi;
        this.logisticaApi = logisticaApi;
    }

    // Entregas con estado ENTREGADA, de la más reciente a la más antigua.
    public List<EntregaPublicaDTO> obtenerEntregasPublicas() {
        List<EntregaDTO> entregas = Intento.de("entregas", logisticaApi::obtenerEntregas, List.<EntregaDTO>of());
        LocalDate hoy = LocalDate.now();

        List<EntregaDTO> entregadas = entregas.stream()
                .filter(e -> "ENTREGADA".equals(e.estado()))
                .sorted(Comparator.comparing(EntregaDTO::fechaEntrega, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        return IntStream.range(0, entregadas.size())
                .mapToObj(i -> aEntregaPublica(entregadas.get(i), i, hoy))
                .toList();
    }

    public List<EntregaPublicaDTO> destacadas(List<EntregaPublicaDTO> entregas) {
        return entregas.stream().limit(CANTIDAD_DESTACADAS).toList();
    }

    // No hay un endpoint de estadísticas: se cuentan los listados existentes.
    public LandingStatsDTO obtenerEstadisticas(List<EntregaPublicaDTO> entregasPublicas) {
        String entidades = contar("entidades", () -> donantesApi.obtenerEntidadesBeneficiarias().size());
        String camiones = contar("camiones", () -> logisticaApi.obtenerCamiones().size());
        String donantes = contar("donantes", () ->
                donantesApi.obtenerPersonas().size() + donantesApi.obtenerPersonasJuridicas().size());
        return new LandingStatsDTO(formatear(entregasPublicas.size()), entidades, donantes, camiones);
    }

    // JSON para embeber en un <script type="application/json">: se escapa "<" para que un texto
    // que venga del back no pueda cerrar la etiqueta script.
    public String aJsonSeguro(Object datos) {
        return jsonMapper.writeValueAsString(datos).replace("<", "\\u003c");
    }

    private EntregaPublicaDTO aEntregaPublica(EntregaDTO entrega, int indice, LocalDate hoy) {
        String entidad = entrega.entidadBeneficiaria() != null && entrega.entidadBeneficiaria().razonSocial() != null
                ? entrega.entidadBeneficiaria().razonSocial() : "Entidad beneficiaria";
        String descripcion = entrega.donacion() != null && entrega.donacion().descripcion() != null
                ? entrega.donacion().descripcion() : "Donación";
        String donante = entrega.donacion() != null && entrega.donacion().donante() != null
                && entrega.donacion().donante().razonSocial() != null
                ? entrega.donacion().donante().razonSocial() : "Donante anónimo";

        LocalDateTime fecha = entrega.fechaEntrega();
        double[] coordenada = COORDENADAS_MOCK[indice % COORDENADAS_MOCK.length];

        // TODO: el back no expone categoría por entrega, por eso va null (el filtro de categoría no aplica).
        return new EntregaPublicaDTO(
                entidad,
                descripcion,
                donante,
                fecha != null ? fecha.format(FECHA_COMPLETA) : SIN_DATO,
                fecha != null ? fecha.format(FECHA_CORTA) : SIN_DATO,
                periodoDe(fecha, hoy),
                null,
                coordenada[0],
                coordenada[1]);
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
