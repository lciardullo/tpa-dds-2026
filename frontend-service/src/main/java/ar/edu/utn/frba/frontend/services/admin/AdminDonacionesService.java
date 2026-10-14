package ar.edu.utn.frba.frontend.services.admin;

import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionFila;
import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionNuevaForm;
import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonanteOpcion;
import ar.edu.utn.frba.frontend.dto.CategoriaDTO;
import ar.edu.utn.frba.frontend.dto.DonacionAsignadaDTO;
import ar.edu.utn.frba.frontend.dto.DonacionCreateDTO;
import ar.edu.utn.frba.frontend.dto.DonacionCreateDTO.BienDonadoCreateDTO;
import ar.edu.utn.frba.frontend.dto.DonacionDTO;
import ar.edu.utn.frba.frontend.dto.DonacionDTO.BienDonadoDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaJuridicaDTO;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaDTO;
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

    private final DonantesApiService donantes;

    public AdminDonacionesService(DonantesApiService donantes) {
        this.donantes = donantes;
    }

    // ------------------------------------------------------------ listado

    public List<DonacionFila> filasAdmin() {
        var segmentos = donantes.obtenerDonacionesSegmentadas();
        Map<UUID, String> nombres = nombresDeDonantes();
        Map<Long, String> entidades = new HashMap<>();
        for (var entidad : donantes.obtenerEntidadesBeneficiarias()) entidades.put(entidad.id(), entidad.razonSocial());
        return segmentos.stream().map(d -> {
            var bien = d.bienDonado();
            boolean vencida = bien.fechaVencimiento() != null && bien.fechaVencimiento().isBefore(LocalDate.now());
            boolean enDeposito = "En Depósito".equals(d.estado());
            String estado = switch (d.estado() == null ? "" : d.estado()) {
                case "En Depósito" -> vencida ? "Vencida" : "En depósito";
                case "Asignada" -> "Asignación realizada";
                case "Lista Para Entregar" -> "Lista para entregar";
                case "En Traslado" -> "En traslado";
                case "Entrega Fallida" -> "Entrega fallida";
                default -> d.estado() == null ? "Sin estado" : d.estado();
            };
            String donante = nombres.getOrDefault(d.idDonante(), "Donante sin identificar");
            String entidad = d.idEntidadBeneficiaria() == null ? "—"
                    : entidades.getOrDefault(d.idEntidadBeneficiaria(), "Entidad #" + d.idEntidadBeneficiaria());
            String categoria = bien.subCategoria() != null && bien.subCategoria().categoria() != null
                    ? bien.subCategoria().categoria().nombre() : "—";
            String subcategoria = bien.subCategoria() == null ? "—" : bien.subCategoria().nombre();
            return new DonacionFila(donante, categoria, subcategoria, cantidad(bien),
                    bien.fechaVencimiento() == null ? "No aplica" : bien.fechaVencimiento().format(FECHA),
                    entidad, estado, "Vencida".equals(estado) ? "chip-alert" : "chip-route",
                    (donante + " " + subcategoria + " " + bien.descripcion() + " " + entidad).toLowerCase(Locale.ROOT),
                    enDeposito && !vencida && d.idEntidadBeneficiaria() == null,
                    bien.descripcion() + " · " + cantidad(bien), bien.descripcion(), d.id());
        }).toList();
    }

    public RankingAsignacionDTO ranking(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("La donación elegida no es válida.");
        return donantes.rankingAsignacion(id);
    }

    public void asignar(Long id, Long entidadId) {
        if (id == null || id <= 0 || entidadId == null || entidadId <= 0)
            throw new IllegalArgumentException("Elegí una donación y una entidad válidas.");
        // El backend verifica el estado y que la entidad pertenezca al ranking persistido.
        donantes.asignarDonacion(id, entidadId);
    }

    // TODO: donantes-service no devuelve el id de cada bien ni su estado de entrega. Por eso el estado se
    //  deduce de lo que sí hay: "Vencida" por fecha, "Asignación realizada" si el bien aparece en
    //  /segmentadas/asignadas y "En depósito" en cualquier otro caso. Los estados de traslado/entrega no
    //  se pueden mostrar todavía.
    public List<DonacionFila> filas() {
        return filas(null);
    }

    // Solo los bienes de un donante (idDonante != null) o de todos.
    public List<DonacionFila> filas(UUID idDonante) {
        List<DonacionDTO> donaciones = Intento.de("donaciones", donantes::obtenerDonaciones, List.<DonacionDTO>of());
        Map<UUID, String> nombres = nombresDeDonantes();
        Map<Long, String> entidades = Intento.de("entidades", () -> {
            Map<Long, String> m = new HashMap<>();
            for (EntidadBeneficiariaDTO e : donantes.obtenerEntidadesBeneficiarias()) m.put(e.id(), e.razonSocial());
            return m;
        }, Map.<Long, String>of());
        List<DonacionAsignadaDTO> asignadas = new ArrayList<>(
                Intento.de("donaciones asignadas", donantes::obtenerDonacionesAsignadas, List.<DonacionAsignadaDTO>of()));

        LocalDate hoy = LocalDate.now();
        List<DonacionFila> filas = new ArrayList<>();
        for (DonacionDTO d : donaciones) {
            if (idDonante != null && !idDonante.equals(d.idDonante())) continue;
            String donante = nombres.getOrDefault(d.idDonante(), "Donante sin identificar");
            List<BienDonadoDTO> bienes = d.bienesDonados() != null ? d.bienesDonados() : List.of();
            for (BienDonadoDTO bien : bienes) {
                DonacionAsignadaDTO asignada = tomarAsignada(asignadas, d.id(), bien);
                boolean vencida = bien.fechaVencimiento() != null && bien.fechaVencimiento().isBefore(hoy);
                String estado = vencida ? "Vencida" : asignada != null ? "Asignación realizada" : "En depósito";
                String chip = vencida ? "chip-alert" : "chip-route";
                String entidad = asignada != null
                        ? entidades.getOrDefault(asignada.idEntidadBeneficiaria(), "Entidad #" + asignada.idEntidadBeneficiaria())
                        : "—";
                String categoria = bien.subCategoria() != null && bien.subCategoria().categoria() != null
                        ? bien.subCategoria().categoria().nombre() : "—";
                String subcategoria = bien.subCategoria() != null ? bien.subCategoria().nombre() : "—";
                filas.add(new DonacionFila(
                        donante, categoria, subcategoria, cantidad(bien),
                        bien.fechaVencimiento() != null ? bien.fechaVencimiento().format(FECHA) : "No aplica",
                        entidad, estado, chip,
                        (donante + " " + subcategoria + " " + bien.descripcion() + " " + entidad).toLowerCase(Locale.ROOT),
                        asignada == null && !vencida,
                        bien.descripcion() + " · " + cantidad(bien),
                        bien.descripcion()));
            }
        }
        return filas;
    }

    // ------------------------------------------------------------ alta de donación

    public List<DonanteOpcion> donantesParaElegir() {
        List<DonanteOpcion> opciones = new ArrayList<>();
        for (DonantePersonaDTO p : Intento.de("personas", donantes::obtenerPersonas, List.<DonantePersonaDTO>of())) {
            opciones.add(new DonanteOpcion(p.id(), p.nombre() + " " + p.apellido() + " · DNI " + p.dni()));
        }
        for (DonantePersonaJuridicaDTO j : Intento.de("personas jurídicas", donantes::obtenerPersonasJuridicas,
                List.<DonantePersonaJuridicaDTO>of())) {
            opciones.add(new DonanteOpcion(j.id(), j.razonSocial()));
        }
        opciones.sort((a, b) -> a.etiqueta().compareToIgnoreCase(b.etiqueta()));
        return opciones;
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
        if (f.idDonante() == null) {
            throw new IllegalArgumentException("Elegí la persona donante.");
        }
        if (f.descripcion() == null || f.descripcion().isBlank()) {
            throw new IllegalArgumentException("Falta completar la descripción general.");
        }
        int cantidadDeBienes = tamanio(f.bienDescripcion());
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
                    null,   // TODO: la maqueta no tiene carga de fotos del bien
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

    // Busca (y consume) la asignación que corresponde a este bien: misma donación, subcategoría, descripción y cantidad.
    private DonacionAsignadaDTO tomarAsignada(List<DonacionAsignadaDTO> asignadas, Long idDonacion, BienDonadoDTO bien) {
        for (int i = 0; i < asignadas.size(); i++) {
            DonacionAsignadaDTO a = asignadas.get(i);
            BienDonadoDTO b = a.bienDonado();
            if (b != null && idDonacion != null && idDonacion.equals(a.idDonacion())
                    && java.util.Objects.equals(b.descripcion(), bien.descripcion())
                    && java.util.Objects.equals(idSub(b), idSub(bien))
                    && b.cantidad() != null && bien.cantidad() != null && b.cantidad().compareTo(bien.cantidad()) == 0) {
                return asignadas.remove(i);
            }
        }
        return null;
    }

    private Long idSub(BienDonadoDTO bien) {
        return bien.subCategoria() != null ? bien.subCategoria().id() : null;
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
            return LocalDate.parse(texto.trim());
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha de vencimiento del bien #" + (indice + 1) + " no es válida.");
        }
    }

    private int tamanio(List<?> lista) {
        return lista == null ? 0 : lista.size();
    }
}
