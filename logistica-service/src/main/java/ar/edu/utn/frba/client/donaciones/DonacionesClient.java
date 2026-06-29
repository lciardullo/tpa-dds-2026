package ar.edu.utn.frba.client.donaciones;

import ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto;
import ar.edu.utn.frba.client.notificacion.medioContacto.TipoMedio;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.entrega.DonacionResponse;
import ar.edu.utn.frba.dtos.entrega.DonanteResponse;
import ar.edu.utn.frba.dtos.entrega.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DonacionesClient {

    private final RestClient restClient;

    public DonacionesClient(@Value("${services.donaciones.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public EntidadBeneficiariaResponse obtenerEntidadBeneficiaria(Long entidadId) {
        try {
            EntidadBeneficiariaResponse entidadBeneficiaria = restClient.get()
                    .uri("/api/v1/entidades-beneficiarias/{id}", entidadId)
                    .retrieve()
                    .body(EntidadBeneficiariaResponse.class);

            if (entidadBeneficiaria == null) {
                throw new BusinessException("No se encontro la entidad beneficiaria con id " + entidadId);
            }
            return entidadBeneficiaria;
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo obtener la entidad beneficiaria con id " + entidadId);
        }
    }

    public DonacionResponse obtenerDonacion(Long donacionId) {
        try {
            DonacionApiResponse donacion = restClient.get()
                    .uri("/api/v1/donaciones/{id}", donacionId)
                    .retrieve()
                    .body(DonacionApiResponse.class);

            if (donacion == null) {
                throw new BusinessException("No se encontro la donacion con id " + donacionId);
            }

            return new DonacionResponse(
                    donacion.id(),
                    donacion.descripcion(),
                    obtenerDonante(donacion.idDonante())
            );
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo obtener la donacion con id " + donacionId);
        }
    }

    public List<DonacionAsignadaResponse> obtenerDonacionesAsignadas() {
        try {
            DonacionAsignadaResponse[] donaciones = restClient.get()
                    .uri("/api/v1/donaciones/segmentadas/asignadas")
                    .retrieve()
                    .body(DonacionAsignadaResponse[].class);

            return donaciones == null ? List.of() : List.of(donaciones);
        } catch (RestClientException e) {
            throw new BusinessException("No se pudieron obtener las donaciones asignadas");
        }
    }

    public DonanteResponse obtenerDonante(Long donanteId) {
        DonantePersonaApiResponse persona = obtenerDonantePersona(donanteId);
        if (persona != null) {
            return new DonanteResponse(
                    donanteId,
                    persona.nombre() + " " + persona.apellido(),
                    toMedioContacto(persona.email())
            );
        }

        DonantePersonaJuridicaApiResponse juridica = obtenerDonanteJuridico(donanteId);
        if (juridica != null) {
            return new DonanteResponse(
                    donanteId,
                    juridica.razonSocial(),
                    toMedioContacto(juridica.email())
            );
        }

        throw new BusinessException("No se encontro el donante con id " + donanteId);
    }

    private DonantePersonaApiResponse obtenerDonantePersona(Long donanteId) {
        try {
            return restClient.get()
                    .uri("/api/v1/donantes/personas/{id}", donanteId)
                    .retrieve()
                    .body(DonantePersonaApiResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo obtener el donante persona con id " + donanteId);
        }
    }

    private DonantePersonaJuridicaApiResponse obtenerDonanteJuridico(Long donanteId) {
        try {
            return restClient.get()
                    .uri("/api/v1/donantes/personas-juridicas/{id}", donanteId)
                    .retrieve()
                    .body(DonantePersonaJuridicaApiResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo obtener el donante juridico con id " + donanteId);
        }
    }

    private MedioContacto toMedioContacto(MedioContactoApiResponse medioContacto) {
        if (medioContacto == null || medioContacto.tipo() == null || medioContacto.valor() == null || medioContacto.valor().isBlank()) {
            return null;
        }
        return new MedioContacto(TipoMedio.valueOf(medioContacto.tipo()), medioContacto.valor());
    }

    private record DonacionApiResponse(
            Long id,
            Long idDonante,
            String descripcion,
            List<Object> bienesDonados
    ) {
    }

    private record DonantePersonaApiResponse(
            String nombre,
            String apellido,
            MedioContactoApiResponse email,
            DireccionResponse direccion
    ) {
    }

    private record DonantePersonaJuridicaApiResponse(
            String razonSocial,
            MedioContactoApiResponse email,
            DireccionResponse direccion
    ) {
    }

    public record DonacionAsignadaResponse(
            Long id,
            Long idEntidadBeneficiaria,
            Long idDonacion,
            BienDonadoAsignadoResponse bienDonado,
            DireccionResponse direccionEntidad
    ) {
    }

    public record BienDonadoAsignadoResponse(
            String descripcion,
            BigDecimal cantidad,
            String fotoUrl,
            String fechaVencimiento,
            String estadoArticulo,
            String unidad,
            Object subCategoria
    ) {
    }

    private record MedioContactoApiResponse(
            String tipo,
            String valor
    ) {
    }
}
