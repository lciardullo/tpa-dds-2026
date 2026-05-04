package ar.edu.utn.frba.domain.importador;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

import java.util.Date;

public class DonanteMapper {

    public Donante mapear(String[] fila) {
        validarFila(fila);

        String tipoPersona = fila[0].trim().toUpperCase();
        String documento = fila[2].trim();
        String nombreORazonSocial = fila[3].trim();
        String email = fila[4].trim();
        String telefono = fila[5].trim();

        MedioContacto emailContacto = new MedioContacto(TipoMedio.EMAIL, email);
        MedioContacto telefonoContacto = new MedioContacto(TipoMedio.TELEFONO, telefono);

        return switch (tipoPersona) {
            case "HUMANA" -> mapearHumana(documento, nombreORazonSocial, emailContacto, telefonoContacto);
            case "JURIDICA" -> mapearJuridica(nombreORazonSocial, emailContacto, telefonoContacto);
            default -> throw new IllegalArgumentException("TipoPersona invalido: " + tipoPersona);
        };
    }

    private Donante mapearHumana(
            String documento,
            String nombreCompleto,
            MedioContacto email,
            MedioContacto telefono
    ) {
        String[] partes = separarNombreYApellido(nombreCompleto);

        DonantePersona persona = new DonantePersona(
                partes[0],
                partes[1],
                new Date(),
                documento,
                null
        );

        Donante donante = new Donante(TipoDonante.PERSONA, email);
        donante.agregarMedioContacto(telefono);
        donante.setDonantePersona(persona);
        return donante;
    }

    private Donante mapearJuridica(
            String razonSocial,
            MedioContacto email,
            MedioContacto telefono
    ) {
        DonantePersonaJuridica personaJuridica = new DonantePersonaJuridica(
                null,
                razonSocial
        );

        Donante donante = new Donante(TipoDonante.JURIDICA, email);
        donante.agregarMedioContacto(telefono);
        donante.setDonantePersonaJuridica(personaJuridica);
        return donante;
    }

    private String[] separarNombreYApellido(String nombreCompleto) {
        String texto = nombreCompleto.trim();

        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Nombre/Razon Social vacio");
        }

        String[] partes = texto.split("\\s+", 2);

        String nombre = partes[0];
        String apellido = partes.length > 1 ? partes[1] : "";

        return new String[]{nombre, apellido};
    }

    private void validarFila(String[] fila) {
        if (fila == null || fila.length < 6) {
            throw new IllegalArgumentException("Fila invalida: faltan columnas");
        }

        for (int i = 0; i < 6; i++) {
            if (fila[i] == null || fila[i].trim().isEmpty()) {
                throw new IllegalArgumentException("Fila invalida: columna vacia en posicion " + i);
            }
        }
    }
}
