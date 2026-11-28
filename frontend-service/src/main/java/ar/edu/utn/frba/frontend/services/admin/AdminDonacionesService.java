package ar.edu.utn.frba.frontend.services.admin;

import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionFila;
import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionNuevaForm;
import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonanteOpcion;
import ar.edu.utn.frba.frontend.dto.CategoriaDTO;
import ar.edu.utn.frba.frontend.dto.DonacionCreateDTO;
import ar.edu.utn.frba.frontend.dto.DonacionCreateDTO.BienDonadoCreateDTO;
import ar.edu.utn.frba.frontend.dto.DonacionDTO.BienDonadoDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaJuridicaDTO;
import ar.edu.utn.frba.frontend.dto.RankingAsignacionDTO;
import ar.edu.utn.frba.frontend.services.DonantesApiService;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class AdminDonacionesService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final List<String> ESTADOS = List.of("En depósito", "Asignación realizada", "Lista para entregar",
            "En traslado", "Entregada", "Entrega fallida", "En revisión", "Vencida");

    private final DonantesApiService donantes;

    public AdminDonacionesService(DonantesApiService donantes) {
        this.donantes = donantes;
    }

    // ------------------------------------------------------------ listado

    public List<DonacionFila> filasAdmin() {
        return filasSegmentadas(null);
    }

    public ar.edu.utn.frba.frontend.dto.Pagina<DonacionFila> pagina(UUID donante, String buscar, String estado,
            String categoria, List<String> subcategorias, int pagina) {
        return donantes.donacionesPagina(donante, null, buscar, estadoPersistido(estado), categoria, subcategorias, pagina)
                .map(d -> fila(d, d.nombreDonante(), d.nombreEntidad()));
    }

    public static String estadoPersistido(String estado) {
        return switch (estado == null ? "" : estado) {
            case "En depósito" -> "En Depósito";
            case "Asignación realizada" -> "Asignada";
            case "Lista para entregar" -> "Lista Para Entregar";
            case "En traslado" -> "En Traslado";
            case "Entrega fallida" -> "Entrega Fallida";
            case "En revisión" -> "En Revisión";
            default -> estado;
        };
    }

    private List<DonacionFila> filasSegmentadas(UUID idDonante) {
        var segmentos = donantes.obtenerDonacionesSegmentadas();
        Map<UUID, String> nombres = nombresDeDonantes();
        Map<Long, String> entidades = new HashMap<>();
        for (var entidad : donantes.obtenerEntidadesBeneficiarias()) entidades.put(entidad.id(), entidad.razonSocial());
        return segmentos.stream().filter(d -> idDonante == null || idDonante.equals(d.idDonante()))
                .map(d -> fila(d, nombres.get(d.idDonante()), entidades.get(d.idEntidadBeneficiaria()))).toList();
    }

    private DonacionFila fila(ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO d, String nombreDonante, String nombreEntidad) {
            var bien = d.bienDonado();
            boolean vencida = bien.fechaVencimiento() != null && bien.fechaVencimiento().isBefore(LocalDate.now());
            boolean enDeposito = "En Depósito".equals(d.estado());
            String estado = estadoVisible(d.estado());
            String donante = nombreDonante == null ? "Donante sin identificar" : nombreDonante;
            String entidad = d.idEntidadBeneficiaria() == null ? "—"
                    : nombreEntidad == null ? "Entidad #" + d.idEntidadBeneficiaria() : nombreEntidad;
            String categoria = bien.subCategoria() != null && bien.subCategoria().categoria() != null
                    ? bien.subCategoria().categoria().nombre() : "—";
            String subcategoria = bien.subCategoria() == null ? "—" : bien.subCategoria().nombre();
            return new DonacionFila(donante, categoria, subcategoria, cantidad(bien),
                    bien.fechaVencimiento() == null ? "No aplica" : bien.fechaVencimiento().format(FECHA),
                    entidad, estado, "Vencida".equals(estado) || "En revisión".equals(estado) ? "chip-alert" : "chip-route",
                    (donante + " " + subcategoria + " " + bien.descripcion() + " " + entidad).toLowerCase(Locale.ROOT),
                    enDeposito && !vencida && d.idEntidadBeneficiaria() == null,
                    bien.descripcion() + " · " + cantidad(bien), bien.descripcion(), d.id(),
                    enDeposito && vencida && d.idEntidadBeneficiaria() == null, bien.fotoUrl());
    }

    public static String estadoVisible(String estado) {
        return switch (estado == null ? "" : estado) {
                case "En Depósito" -> "En depósito";
                case "Asignada" -> "Asignación realizada";
                case "Lista Para Entregar" -> "Lista para entregar";
                case "En Traslado" -> "En traslado";
                case "Entrega Fallida" -> "Entrega fallida";
                case "En Revisión" -> "En revisión";
                default -> estado == null ? "Sin estado" : estado;
            };
    }

    public RankingAsignacionDTO ranking(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("La donación elegida no es válida.");
        return donantes.rankingAsignacion(id);
    }

    public void marcarVencida(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("La donación elegida no es válida.");
        donantes.marcarDonacionVencida(id);
    }

    public void actualizarFoto(Long id, String fotoUrl) {
        if (id == null || id <= 0) throw new IllegalArgumentException("La donación elegida no es válida.");
        donantes.actualizarFotoDonacion(id, fotoUrl);
    }

    public void asignar(Long id, Long entidadId, Long necesidadId) {
        if (id == null || id <= 0 || entidadId == null || entidadId <= 0)
            throw new IllegalArgumentException("Elegí una donación y una entidad válidas.");
        // El backend verifica el estado y que la entidad pertenezca al ranking persistido.
        if (necesidadId == null || necesidadId <= 0) throw new IllegalArgumentException("Elegí una necesidad válida.");
        donantes.asignarDonacion(id, entidadId, necesidadId);
    }

    public List<DonacionFila> filas() {
        return filasSegmentadas(null);
    }

    public List<DonacionFila> filas(UUID idDonante) {
        return Intento.de("donaciones segmentadas", () -> filasSegmentadas(idDonante), List.<DonacionFila>of());
    }

    // ------------------------------------------------------------ alta de donación

    public List<DonanteOpcion> buscarDonantes(String consulta) {
        String filtro = consulta == null ? "" : consulta.trim();
        if (filtro.length() < 3) return List.of();
        if (filtro.length() > 100) throw new IllegalArgumentException("La búsqueda admite hasta 100 caracteres.");
        return donantes.buscarDonantes(filtro);
    }

    public DonanteOpcion donanteSeleccionado(UUID id) {
        return id == null ? null : Intento.de("donante seleccionado", () -> donantes.obtenerOpcionDonante(id), null);
    }

    public List<CategoriaDTO> categorias() {
        return Intento.de("categorías", donantes::obtenerCategorias, List.<CategoriaDTO>of());
    }

    // Arma el formulario leyendo los parámetros crudos. No se usa el binding de Spring para las listas porque
    // convierte un valor vacío en lista vacía y parte por comas un valor único (por ejemplo "Fideos, sin TACC"),
    // y eso desalinea las listas paralelas de bienes.
    public DonacionNuevaForm formDesde(Map<String, String[]> p) {
        return new DonacionNuevaForm(
                uuid(primero(p, "idDonante")),
                primero(p, "descripcion"),
                lista(p, "bienDescripcion"),
                parsear(lista(p, "subCategoriaId"), Long::valueOf),
                parsear(lista(p, "cantidad"), java.math.BigDecimal::new),
                lista(p, "unidad"),
                lista(p, "estado"),
                lista(p, "vencimiento"),
                parsear(lista(p, "pesoKg"), java.math.BigDecimal::new),
                parsear(lista(p, "volumenM3"), java.math.BigDecimal::new));
    }

    // Lanza IllegalArgumentException (mensaje apto para mostrar) si el formulario está incompleto.
    public void registrar(DonacionNuevaForm f) {
        registrar(f, List.of());
    }

    public void registrar(DonacionNuevaForm f, List<String> fotos) {
        if (f.idDonante() == null) {
            throw new IllegalArgumentException("Elegí la persona donante.");
        }
        if (f.descripcion() == null || f.descripcion().isBlank()) {
            throw new IllegalArgumentException("Falta completar la descripción general.");
        }
        int cantidadDeBienes = tamanio(f.bienDescripcion());
        if (!fotos.isEmpty() && fotos.size() != cantidadDeBienes) throw new IllegalArgumentException("Revisá las fotos de cada bien.");
        if (cantidadDeBienes == 0) {
            throw new IllegalArgumentException("Cargá al menos un bien.");
        }
        if (tamanio(f.subCategoriaId()) != cantidadDeBienes || tamanio(f.cantidad()) != cantidadDeBienes
                || tamanio(f.unidad()) != cantidadDeBienes || tamanio(f.estado()) != cantidadDeBienes
                || tamanio(f.vencimiento()) != cantidadDeBienes || tamanio(f.pesoKg()) != cantidadDeBienes
                || tamanio(f.volumenM3()) != cantidadDeBienes) {
            throw new IllegalArgumentException("Hay bienes con datos incompletos. Revisalos e intentá de nuevo.");
        }

        List<CategoriaDTO> categorias = donantes.obtenerCategorias();
        List<BienDonadoCreateDTO> bienes = new ArrayList<>();
        for (int i = 0; i < cantidadDeBienes; i++) {
            if (f.bienDescripcion().get(i) == null || f.bienDescripcion().get(i).isBlank()
                    || f.subCategoriaId().get(i) == null || f.cantidad().get(i) == null) {
                throw new IllegalArgumentException("Falta completar datos del bien #" + (i + 1) + ".");
            }
            String estado = f.estado().get(i);
            String vencimiento = f.vencimiento().get(i);
            Long subCategoriaId = f.subCategoriaId().get(i);
            CategoriaDTO categoria = categorias.stream()
                    .filter(c -> c.subCategorias() != null && c.subCategorias().stream()
                            .anyMatch(s -> subCategoriaId.equals(s.id())))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("La subcategoría elegida no está disponible."));
            if (categoria.requiereFechaVencimiento() && (vencimiento == null || vencimiento.isBlank())) {
                throw new IllegalArgumentException("El bien #" + (i + 1) + " requiere fecha de vencimiento por su categoría (" + categoria.nombre() + ").");
            }
            if (categoria.requiereEstado() && (estado == null || estado.isBlank())) {
                throw new IllegalArgumentException("El bien #" + (i + 1) + " requiere indicar su estado por su categoría (" + categoria.nombre() + ").");
            }
            bienes.add(new BienDonadoCreateDTO(
                    f.bienDescripcion().get(i).trim(),
                    f.cantidad().get(i),
                    fotos.isEmpty() ? null : fotos.get(i),
                    fecha(vencimiento, i),
                    estado == null || estado.isBlank() ? null : estado,
                    f.unidad().get(i),
                    f.subCategoriaId().get(i),
                    f.pesoKg().get(i),
                    f.volumenM3().get(i)));
        }
        donantes.crearDonacion(new DonacionCreateDTO(f.idDonante(), f.descripcion().trim(), bienes));
    }

    // ------------------------------------------------------------ helpers

    public Map<UUID, String> nombresDeDonantes() {
        Map<UUID, String> nombres = new HashMap<>();
        for (DonantePersonaDTO p : Intento.de("personas", donantes::obtenerPersonas, List.<DonantePersonaDTO>of())) {
            nombres.put(p.id(), p.nombre() + " " + p.apellido());
        }
        for (DonantePersonaJuridicaDTO j : Intento.de("personas jurídicas", donantes::obtenerPersonasJuridicas,
                List.<DonantePersonaJuridicaDTO>of())) {
            nombres.put(j.id(), j.razonSocial());
        }
        return nombres;
    }

    public String cantidad(BienDonadoDTO bien) {
        String numero = bien.cantidad() != null ? bien.cantidad().stripTrailingZeros().toPlainString() : "?";
        String unidad = bien.unidad() == null ? "" : switch (bien.unidad()) {
            case "KG" -> "kg";
            case "LITRO" -> "L";
            default -> "u.";
        };
        return (numero + " " + unidad).trim();
    }

    private String primero(Map<String, String[]> p, String nombre) {
        String[] valores = p.get(nombre);
        return valores == null || valores.length == 0 ? null : valores[0];
    }

    private List<String> lista(Map<String, String[]> p, String nombre) {
        String[] valores = p.get(nombre);
        return valores == null ? List.of() : java.util.Arrays.asList(valores);
    }

    private UUID uuid(String valor) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return UUID.fromString(valor.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("La persona donante elegida no es válida.");
        }
    }

    // Un valor vacío queda en null (el registrar lo informa como dato faltante).
    private <T> List<T> parsear(List<String> valores, java.util.function.Function<String, T> convertir) {
        List<T> resultado = new ArrayList<>();
        for (String valor : valores) {
            try {
                resultado.add(valor == null || valor.isBlank() ? null : convertir.apply(valor.trim()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Hay valores numéricos inválidos en los bienes.");
            }
        }
        return resultado;
    }

    private LocalDate fecha(String texto, int indice) {
        if (texto == null || texto.isBlank()) return null;
        try {
            LocalDate fecha = LocalDate.parse(texto.trim());
            if (fecha.isBefore(LocalDate.now(java.time.ZoneId.of("America/Argentina/Buenos_Aires"))))
                throw new IllegalArgumentException("La fecha de vencimiento del bien #" + (indice + 1) + " no puede ser anterior a hoy.");
            return fecha;
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha de vencimiento del bien #" + (indice + 1) + " no es válida.");
        }
    }

    private int tamanio(List<?> lista) {
        return lista == null ? 0 : lista.size();
    }
}
