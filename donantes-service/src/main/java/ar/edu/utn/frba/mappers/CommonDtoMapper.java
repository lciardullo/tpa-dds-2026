package ar.edu.utn.frba.mappers;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoResponse;
import ar.edu.utn.frba.dtos.commonDto.EmailRequest;
import ar.edu.utn.frba.dtos.commonDto.EmailResponse;
import ar.edu.utn.frba.dtos.commonDto.TelefonoRequest;
import ar.edu.utn.frba.dtos.commonDto.TelefonoResponse;

public final class CommonDtoMapper {

    private CommonDtoMapper() {
    }

    public static Direccion toDireccion(DireccionRequest request) {
        if (request == null) {
            return null;
        }
        return new Direccion(request.calle(), request.numero(), request.ciudad(), request.provincia());
    }

    public static DireccionResponse toDireccionResponse(Direccion direccion) {
        if (direccion == null) {
            return null;
        }
        return new DireccionResponse(
                direccion.getCalle(),
                direccion.getNumero(),
                direccion.getCiudad(),
                direccion.getProvincia()
        );
    }

    public static MedioContacto toMedioContacto(MedioContactoRequest request) {
        if (request == null) {
            return null;
        }
        return new MedioContacto(request.tipo(), request.valor());
    }

    public static MedioContactoResponse toMedioContactoResponse(MedioContacto medioContacto) {
        if (medioContacto == null) {
            return null;
        }
        return new MedioContactoResponse(medioContacto.getTipo(), medioContacto.getValor());
    }

    public static MedioContacto toEmail(EmailRequest request) {
        if (request == null) {
            return null;
        }
        return new MedioContacto(TipoMedio.EMAIL, request.valor());
    }

    public static EmailResponse toEmailResponse(MedioContacto email) {
        if (email == null) {
            return null;
        }
        return new EmailResponse(email.getValor());
    }

    public static MedioContacto toTelefono(MedioContactoRequest request) {
        if (request == null) {
            return null;
        }
        return new MedioContacto(TipoMedio.TELEFONO, request.valor());
    }

    public static TelefonoResponse toTelefonoResponse(MedioContacto telefono) {
        if (telefono == null) {
            return null;
        }
        return new TelefonoResponse(telefono.getValor());
    }
}

