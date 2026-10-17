package ar.edu.utn.frba.frontend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

// Modelos de vista y formulario de las pantallas de donaciones del admin.
public final class AdminDonacionesVistas {

    private AdminDonacionesVistas() {
    }

    // Una fila por bien donado.
    public record DonacionFila(
            String donante,
            String categoria,
            String subcategoria,
            String cantidad,
            String vencimiento,
            String entidad,
            String estado,
            String chip,
            String searchText,
            boolean asignable,
            String bien,
            String descripcion,
            Long idSegmentada,
            boolean puedeMarcarVencida,
            String fotoUrl) {
        public DonacionFila(String donante, String categoria, String subcategoria, String cantidad,
                String vencimiento, String entidad, String estado, String chip, String searchText,
                boolean asignable, String bien, String descripcion, Long idSegmentada, boolean puedeMarcarVencida) {
            this(donante, categoria, subcategoria, cantidad, vencimiento, entidad, estado, chip,
                    searchText, asignable, bien, descripcion, idSegmentada, puedeMarcarVencida, null);
        }
        public DonacionFila(String donante, String categoria, String subcategoria, String cantidad,
                String vencimiento, String entidad, String estado, String chip, String searchText,
                boolean asignable, String bien, String descripcion, Long idSegmentada) {
            this(donante, categoria, subcategoria, cantidad, vencimiento, entidad, estado, chip,
                    searchText, asignable, bien, descripcion, idSegmentada, false);
        }
        public DonacionFila(String donante, String categoria, String subcategoria, String cantidad,
                String vencimiento, String entidad, String estado, String chip, String searchText,
                boolean asignable, String bien, String descripcion) {
            this(donante, categoria, subcategoria, cantidad, vencimiento, entidad, estado, chip,
                    searchText, asignable, bien, descripcion, null);
        }
    }

    public record DonanteOpcion(UUID id, String etiqueta, String dni) {
        public DonanteOpcion(UUID id, String etiqueta) { this(id, etiqueta, ""); }
    }

    // Campos de donaciones-nueva.html. Los bienes llegan como listas paralelas (un elemento por bien):
    // todos los selects/inputs de un bien se envían siempre, así que las listas tienen el mismo largo.
    public record DonacionNuevaForm(
            UUID idDonante,
            String descripcion,
            List<String> bienDescripcion,
            List<Long> subCategoriaId,
            List<BigDecimal> cantidad,
            List<String> unidad,
            List<String> estado,
            List<String> vencimiento,
            List<BigDecimal> pesoKg,
            List<BigDecimal> volumenM3) {
    }
}
