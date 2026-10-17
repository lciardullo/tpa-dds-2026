package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionDTO(
        Long id,
        UUID idDonante,
        String tipoDonante,
        String descripcion,
        List<BienDonadoDTO> bienesDonados) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record BienDonadoDTO(
            String descripcion,
            BigDecimal cantidad,
            LocalDate fechaVencimiento,
            String estadoArticulo,
            String unidad,
            SubCategoriaDTO subCategoria,
            String fotoUrl) {
        public BienDonadoDTO(String descripcion, BigDecimal cantidad, LocalDate fechaVencimiento,
                String estadoArticulo, String unidad, SubCategoriaDTO subCategoria) {
            this(descripcion, cantidad, fechaVencimiento, estadoArticulo, unidad, subCategoria, null);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SubCategoriaDTO(Long id, String nombre, CategoriaResumenDTO categoria) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CategoriaResumenDTO(Long id, String nombre) {
    }
}
