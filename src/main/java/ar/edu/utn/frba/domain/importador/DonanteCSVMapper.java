package ar.edu.utn.frba.domain.importador;
import java.util.List;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;
import ar.edu.utn.frba.domain.donante.Representante;
import ar.edu.utn.frba.domain.medioContacto.Email;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.medioContacto.Telefono;


public class DonanteCSVMapper {

    public Donante mapear(String[] fila) {
        validarFila(fila);

        String tipoPersona = fila[0].trim().toUpperCase();
        String tipoDoc = fila[1].trim();
        String documento = fila[2].trim();
        String nombreORazonSocial = fila[3].trim();
        String email = fila[4].trim();
        String telefono = fila[5].trim();

        MedioContacto emailContacto = new Email(email);
        MedioContacto telefonoContacto = new Telefono(telefono);
        List<MedioContacto> medios = List.of(emailContacto, telefonoContacto);

        switch (tipoPersona) {
            case "HUMANA":
                return mapearHumana(documento, nombreORazonSocial, emailContacto, medios);

            case "JURIDICA":
                return mapearJuridica(nombreORazonSocial, emailContacto, medios);

            default:
                throw new IllegalArgumentException("TipoPersona inválido: " + tipoPersona);
        }
    }

    private DonantePersona mapearHumana(
            String documento,
            String nombreCompleto,
            MedioContacto medioPreferido,
            List<MedioContacto> mediosContacto
    ) {
        String[] partes = separarNombreYApellido(nombreCompleto);

        String nombre = partes[0];
        String apellido = partes[1];

        return new DonantePersona(
                nombre,
                apellido,
                0,
                documento,
                null,
                null,
                medioPreferido,
                null,
                mediosContacto
        );
    }

    private DonantePersonaJuridica mapearJuridica(
            String razonSocial,
            MedioContacto medioPreferido,
            List<MedioContacto> mediosContacto
    ) {
        Representante representante = null;

        return new DonantePersonaJuridica(
                razonSocial,
                null,
                null,
                null,
                mediosContacto,
                representante
        );
    }

    private String[] separarNombreYApellido(String nombreCompleto) {
        String texto = nombreCompleto.trim();

        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Nombre/Razón Social vacío");
        }

        String[] partes = texto.split("\\s+", 2);

        String nombre = partes[0];
        String apellido = partes.length > 1 ? partes[1] : "";

        return new String[]{nombre, apellido};
    }

    private void validarFila(String[] fila) {
        if (fila == null || fila.length < 6) {
            throw new IllegalArgumentException("Fila inválida: faltan columnas");
        }

        for (int i = 0; i < 6; i++) {
            if (fila[i] == null || fila[i].trim().isEmpty()) {
                throw new IllegalArgumentException("Fila inválida: columna vacía en posición " + i);
            }
        }
    }
}