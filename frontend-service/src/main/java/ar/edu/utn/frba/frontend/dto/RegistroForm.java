package ar.edu.utn.frba.frontend.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Campos de registro.html. Solo viajan los de la sección elegida: el JS deshabilita los controles de las
// secciones ocultas, por eso cada sección tiene sus propios nombres y el resto llega en null.
public record RegistroForm(
        String rol,                 // "donante" | "beneficiaria"
        String tipoPersona,         // "fisica" | "juridica" (solo donante)

        // Donante persona física
        String nombre,
        String apellido,
        String dni,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate nacimiento,
        String genero,
        String calle,
        String numero,
        String ciudad,
        String provincia,
        String email,
        String telefono,
        String contactoPreferido,

        // Donante persona jurídica
        String razonSocial,
        String tipoAsociacion,
        Long rubroId,
        String jCalle,
        String jNumero,
        String jCiudad,
        String jProvincia,
        String jEmail,
        String repNombre,
        String repApellido,
        String repDoc,

        // Entidad beneficiaria
        String bRazonSocial,
        String bCalle,
        String bNumero,
        String bCiudad,
        String bProvincia,
        String bTelefono,
        String bEmail,
        String bRepNombre,
        String bRepEmail,

        String password,
        String passwordConfirmacion) {

    public RegistroForm sinCredenciales() {
        return new RegistroForm(rol, tipoPersona, nombre, apellido, dni, nacimiento, genero, calle, numero, ciudad, provincia, email, telefono, contactoPreferido, razonSocial, tipoAsociacion, rubroId, jCalle, jNumero, jCiudad, jProvincia, jEmail, repNombre, repApellido, repDoc, bRazonSocial, bCalle, bNumero, bCiudad, bProvincia, bTelefono, bEmail, bRepNombre, bRepEmail, null, null);
    }

    public boolean esBeneficiaria() {
        return "beneficiaria".equals(rol);
    }

    public boolean esJuridica() {
        return "juridica".equals(tipoPersona);
    }

    // No incluir las contraseñas si alguien loguea el form.
    @Override
    public String toString() {
        return "RegistroForm[rol=" + rol + ", tipoPersona=" + tipoPersona + "]";
    }
}
