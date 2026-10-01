package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

import ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto;
import ar.edu.utn.frba.client.notificacion.medioContacto.TipoMedio;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public class DonacionesClient {

    private static final double LATITUD_PRUEBA = -34.6037;
    private static final double LONGITUD_PRUEBA = -58.3816;

    private final RestClient restClient;

    public DonacionesClient(@Value("${services.donaciones.base-url}") String baseUrl,
                            @Value("${services.donaciones.api-token:}") String apiToken) {
        RestClient.Builder builder = RestClient.builder().baseUrl(baseUrl);
        if (apiToken != null && !apiToken.isBlank()) {
            builder.defaultHeader("X-API-Token", apiToken);
        }
        this.restClient = builder.build();
    }

    public EntidadBeneficiaria obtenerEntidadBeneficiaria(Long entidadId) {
        try {
            EntidadBeneficiariaApiResponse entidadBeneficiaria = restClient.get()
                    .uri("/api/v1/entidades-beneficiarias/{id}", entidadId)
                    .retrieve()
                    .body(EntidadBeneficiariaApiResponse.class);

            if (entidadBeneficiaria == null) {
                throw new BusinessException("No se encontro la entidad beneficiaria con id " + entidadId);
            }
            return toEntidadBeneficiaria(entidadBeneficiaria);
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo obtener la entidad beneficiaria con id " + entidadId);
        }
    }

    public Donacion obtenerDonacion(Long donacionId) {
        try {
            DonacionApiResponse donacion = restClient.get()
                    .uri("/api/v1/donaciones/{id}", donacionId)
                    .retrieve()
                    .body(DonacionApiResponse.class);

            if (donacion == null) {
                throw new BusinessException("No se encontro la donacion con id " + donacionId);
            }

            return new Donacion(
                    donacion.id(),
                    donacion.descripcion(),
                    obtenerDonante(donacion.idDonante(), donacion.tipoDonante())
            );
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo obtener la donacion con id " + donacionId);
        }
    }

    public List<Donacion> obtenerDonacionesAsignadas() {
        try {
            DonacionAsignadaResponse[] donaciones = restClient.get()
                    .uri("/api/v1/donaciones/segmentadas/asignadas")
                    .retrieve()
                    .body(DonacionAsignadaResponse[].class);

            if (donaciones == null) {
                return List.of();
            }

            return List.of(donaciones).stream()
                    .map(this::toDonacionAsignada)
                    .toList();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudieron obtener las donaciones asignadas");
        }
    }

    public Donante obtenerDonante(UUID donanteId, String tipoDonante) {
        if ("PERSONA".equals(tipoDonante)) {
            DonantePersonaApiResponse persona = obtenerDonantePersona(donanteId);
            return new Donante(
                    donanteId,
                    persona.nombre() + " " + persona.apellido(),
                    toMedioContacto(persona.email(), TipoMedio.EMAIL)
            );
        }
        if ("JURIDICA".equals(tipoDonante)) {
            DonantePersonaJuridicaApiResponse juridica = obtenerDonanteJuridico(donanteId);
            return new Donante(
                    donanteId,
                    juridica.razonSocial(),
                    toMedioContacto(juridica.email(), TipoMedio.EMAIL)
            );
        }
        throw new BusinessException("El tipo de donante es invalido para el donante con id " + donanteId);
    }

    public void marcarListaParaEntregar(Long donacionId) {
        try {
            restClient.patch()
                    .uri("/api/v1/donaciones/segmentadas/{id}/lista-para-entregar", donacionId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo marcar la donacion como lista para entregar");
        }
    }

    public void marcarEnTraslado(Long donacionId) {
        try {
            restClient.patch()
                    .uri("/api/v1/donaciones/segmentadas/{id}/en-traslado", donacionId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo marcar la donacion en traslado");
        }
    }

    public void marcarEntregada(Long donacionId) {
        try {
            restClient.patch()
                    .uri("/api/v1/donaciones/segmentadas/{id}/entregada", donacionId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo marcar la donacion como entregada");
        }
    }

    public void marcarEntregaFallida(Long donacionId) {
        try {
            restClient.patch()
                    .uri("/api/v1/donaciones/segmentadas/{id}/entrega-fallida", donacionId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo marcar la donacion con entrega fallida");
        }
    }

    public void marcarEnDeposito(Long donacionId) {
        try {
            restClient.patch()
                    .uri("/api/v1/donaciones/segmentadas/{id}/en-deposito", donacionId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo marcar la donacion en deposito");
        }
    }

    public void replanificar(Long donacionId) {
        try {
            restClient.patch()
                    .uri("/api/v1/donaciones/segmentadas/{id}/replanificar", donacionId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BusinessException("No se pudo replanificar la donacion");
        }
    }

    private DonantePersonaApiResponse obtenerDonantePersona(UUID donanteId) {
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

    private DonantePersonaJuridicaApiResponse obtenerDonanteJuridico(UUID donanteId) {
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

    private MedioContacto toMedioContacto(MedioContactoApiResponse medioContacto, TipoMedio tipoPredeterminado) {
        if (medioContacto == null || medioContacto.valor() == null || medioContacto.valor().isBlank()) {
            return null;
        }
        TipoMedio tipo = medioContacto.tipo() == null || medioContacto.tipo().isBlank()
                ? tipoPredeterminado
                : TipoMedio.valueOf(medioContacto.tipo());
        return new MedioContacto(tipo, medioContacto.valor());
    }

    private EntidadBeneficiaria toEntidadBeneficiaria(EntidadBeneficiariaApiResponse entidadBeneficiaria) {
        return new EntidadBeneficiaria(
                entidadBeneficiaria.id(),
                entidadBeneficiaria.razonSocial(),
                toMedioContacto(entidadBeneficiaria.telefono(), TipoMedio.TELEFONO),
                entidadBeneficiaria.mails() == null
                        ? List.of()
                        : entidadBeneficiaria.mails().stream()
                                .map(mail -> toMedioContacto(mail, TipoMedio.EMAIL))
                                .filter(Objects::nonNull)
                                .toList(),
                toDireccion(entidadBeneficiaria.direccion())
        );
    }

    private Direccion toDireccion(DireccionResponse direccion) {
        if (direccion == null) {
            return null;
        }
        return new Direccion(
                direccion.calle(),
                direccion.numero(),
                direccion.ciudad(),
                direccion.provincia(),
                LATITUD_PRUEBA,
                LONGITUD_PRUEBA
        );
    }

    private Donacion toDonacionAsignada(DonacionAsignadaResponse donacion) {
        return new Donacion(
                donacion.idDonacion(),
                null,
                null,
                donacion.idEntidadBeneficiaria() == null
                        ? null
                        : new EntidadBeneficiaria(donacion.idEntidadBeneficiaria(), null, null, List.of(), null),
                toDireccion(donacion.direccionEntidad()),
                donacion.bienDonado() == null ? null : donacion.bienDonado().pesoKg(),
                donacion.bienDonado() == null ? null : donacion.bienDonado().volumenM3(),
                donacion.id()
        );
    }

    private record DonacionApiResponse(
            Long id,
            UUID idDonante,
            String tipoDonante,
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

    private record EntidadBeneficiariaApiResponse(
            Long id,
            String razonSocial,
            MedioContactoApiResponse telefono,
            List<MedioContactoApiResponse> mails,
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
            Object subCategoria,
            Double pesoKg,
            Double volumenM3
    ) {
    }

    private record MedioContactoApiResponse(
            String tipo,
            String valor
    ) {
    }
}
