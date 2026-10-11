package ar.edu.utn.frba.frontend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// Body de POST /api/v1/donaciones (donantes-service).
public record DonacionCreateDTO(UUID idDonante, String descripcion, List<BienDonadoCreateDTO> bienesDonados) {

    public record BienDonadoCreateDTO(
            String descripcion,
            BigDecimal cantidad,
            String fotoUrl,
            LocalDate fechaVencimiento,
            String estadoArticulo,
            String unidad,
            Long subCategoriaId,
            BigDecimal pesoKg,
            BigDecimal volumenM3) {
    }
}
