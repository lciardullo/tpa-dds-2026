package ar.edu.utn.frba.domain.adapter.adapterDonaciones;

import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.commonDto.EmailResponse;
import ar.edu.utn.frba.dtos.commonDto.TelefonoResponse;
import ar.edu.utn.frba.dtos.entrega.DonacionResponse;
import ar.edu.utn.frba.dtos.entrega.DonanteResponse;
import ar.edu.utn.frba.dtos.entrega.EntidadBeneficiariaResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class DonacionesAdapterMapper {

    public Entrega toEntrega(Donacion donacion) {
        return new Entrega(
                null,
                donacion.entidadBeneficiaria() == null || donacion.entidadBeneficiaria().id() == null
                        ? null
                        : donacion.entidadBeneficiaria().id().toString(),
                donacion.idDonacion() == null ? null : donacion.idDonacion().toString(),
                donacion.idDonacionSegmentada() == null ? null : donacion.idDonacionSegmentada().toString(),
                donacion.direccionEntrega(),
                defaultIfNull(donacion.pesoKg()),
                defaultIfNull(donacion.volumenM3()),
                EstadoEntrega.PENDIENTE,
                null,
                null,
                false
        );
    }

    public EntidadBeneficiariaResponse toEntidadBeneficiariaResponse(EntidadBeneficiaria entidadBeneficiaria) {
        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.id(),
                entidadBeneficiaria.razonSocial(),
                entidadBeneficiaria.telefono() == null ? null : new TelefonoResponse(entidadBeneficiaria.telefono().getValor()),
                entidadBeneficiaria.mails() == null
                        ? List.of()
                        : entidadBeneficiaria.mails().stream()
                                .filter(Objects::nonNull)
                                .map(mail -> new EmailResponse(mail.getValor()))
                                .toList(),
                entidadBeneficiaria.direccion() == null
                        ? null
                        : new DireccionResponse(
                                entidadBeneficiaria.direccion().getCalle(),
                                entidadBeneficiaria.direccion().getNumero(),
                                entidadBeneficiaria.direccion().getCiudad(),
                                entidadBeneficiaria.direccion().getProvincia()
                        )
        );
    }

    public DonacionResponse toDonacionResponse(Donacion donacion) {
        return new DonacionResponse(
                donacion.idDonacion(),
                donacion.descripcion(),
                toDonanteResponse(donacion.donante())
        );
    }

    public DonanteResponse toDonanteResponse(Donante donante) {
        return new DonanteResponse(
                donante.id(),
                donante.nombre(),
                donante.medioContacto()
        );
    }

    private double defaultIfNull(Double value) {
        return value == null ? 0d : value;
    }
}
