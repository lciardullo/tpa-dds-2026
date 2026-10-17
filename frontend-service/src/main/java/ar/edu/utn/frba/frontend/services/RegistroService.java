package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DireccionDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaCreateDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaJuridicaCreateDTO;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaCreateDTO;
import ar.edu.utn.frba.frontend.dto.MedioContactoDTO;
import ar.edu.utn.frba.frontend.dto.RegistroForm;
import ar.edu.utn.frba.frontend.dto.RepresentanteDTO;
import org.springframework.stereotype.Service;

import java.util.List;

// Traduce el formulario de registro al alta que espera donantes-service.
// La cuenta de acceso se crea en los coordinadores de alta pública y administrativa.
// TODO: el back no guarda tipo de documento ni documento del representante de la jurídica,
//  ni el representante de la entidad beneficiaria; esos datos del formulario se descartan por ahora.
@Service
public class RegistroService {

    private static final int LARGO_MINIMO_PASSWORD = 8;

    private final DonantesApiService donantesApi;

    public RegistroService(DonantesApiService donantesApi) {
        this.donantesApi = donantesApi;
    }

    // Lanza IllegalArgumentException (mensaje apto para mostrar) si falta algo; las fallas del
    // servicio se propagan tal cual para que las maneje el controller.
    public void registrar(RegistroForm form) {
        validarPassword(form);
        if (form.esBeneficiaria()) {
            registrarEntidad(form);
        } else {
            registrarDonante(form);
        }
    }

    // Alta de un donante sin contraseña: es lo que usa el admin cuando registra a alguien en el depósito.
    public void registrarDonante(RegistroForm form) {
        if (form.esJuridica()) {
            registrarJuridica(form);
        } else {
            registrarPersona(form);
        }
    }

    private void registrarPersona(RegistroForm f) {
        donantesApi.crearPersona(persona(f));
    }

    DonantePersonaCreateDTO persona(RegistroForm f) {
        exigir(f.nombre(), "nombre");
        exigir(f.apellido(), "apellido");
        exigir(f.dni(), "número de documento");
        exigir(f.nacimiento(), "fecha de nacimiento");
        exigir(f.genero(), "género");
        exigir(f.email(), "email");

        // El back guarda un solo medio de contacto: el preferido. Si eligió teléfono/WhatsApp pero no
        // cargó teléfono, se usa el email.
        boolean usaTelefono = !"EMAIL".equals(f.contactoPreferido()) && hay(f.telefono());
        MedioContactoDTO medio = usaTelefono
                ? new MedioContactoDTO(f.contactoPreferido(), f.telefono().trim())
                : new MedioContactoDTO("EMAIL", f.email().trim());

        return new DonantePersonaCreateDTO(
                f.nombre().trim(), f.apellido().trim(),
                direccion(f.calle(), f.numero(), f.ciudad(), f.provincia()),
                f.dni().trim(), f.nacimiento(), f.genero(), medio);
    }

    private void registrarJuridica(RegistroForm f) {
        donantesApi.crearPersonaJuridica(juridica(f));
    }

    DonantePersonaJuridicaCreateDTO juridica(RegistroForm f) {
        exigir(f.razonSocial(), "razón social");
        exigir(f.tipoAsociacion(), "tipo");
        exigir(f.rubroId(), "rubro");
        exigir(f.jEmail(), "email de contacto");
        exigir(f.repNombre(), "nombre de la persona representante");

        String representante = (f.repNombre().trim() + " " + (f.repApellido() == null ? "" : f.repApellido().trim())).trim();
        return new DonantePersonaJuridicaCreateDTO(
                f.razonSocial().trim(), f.tipoAsociacion(), f.rubroId(),
                List.of(new RepresentanteDTO(representante)),
                direccion(f.jCalle(), f.jNumero(), f.jCiudad(), f.jProvincia()),
                new MedioContactoDTO("EMAIL", f.jEmail().trim()));
    }

    private void registrarEntidad(RegistroForm f) {
        exigir(f.bRazonSocial(), "razón social");
        exigir(f.bTelefono(), "teléfono");
        exigir(f.bEmail(), "email de la entidad");

        donantesApi.crearEntidadBeneficiaria(new EntidadBeneficiariaCreateDTO(
                f.bRazonSocial().trim(),
                direccion(f.bCalle(), f.bNumero(), f.bCiudad(), f.bProvincia()),
                new EntidadBeneficiariaCreateDTO.ValorDTO(f.bTelefono().trim()),
                List.of(new EntidadBeneficiariaCreateDTO.ValorDTO(f.bEmail().trim()))));
    }

    private void validarPassword(RegistroForm f) {
        if (f.password() == null || f.password().length() < LARGO_MINIMO_PASSWORD) {
            throw new IllegalArgumentException("La contraseña debe tener al menos " + LARGO_MINIMO_PASSWORD + " caracteres.");
        }
        if (!f.password().equals(f.passwordConfirmacion())) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }
    }

    private DireccionDTO direccion(String calle, String numero, String ciudad, String provincia) {
        exigir(calle, "calle");
        exigir(numero, "número de la dirección");
        exigir(ciudad, "ciudad");
        exigir(provincia, "provincia");
        return new DireccionDTO(calle.trim(), numero.trim(), ciudad.trim(), provincia.trim());
    }

    private void exigir(Object valor, String campo) {
        boolean vacio = valor == null || (valor instanceof String s && s.isBlank());
        if (vacio) {
            throw new IllegalArgumentException("Falta completar: " + campo + ".");
        }
    }

    private boolean hay(String valor) {
        return valor != null && !valor.isBlank();
    }
}
