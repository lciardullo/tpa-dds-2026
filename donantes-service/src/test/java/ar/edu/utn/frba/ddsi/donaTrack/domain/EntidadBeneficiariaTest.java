package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class EntidadBeneficiariaTest {
    private final Direccion unaDireccion = new Direccion("", "", "", "");
    private final MedioContacto unTelefono = new MedioContacto(TipoMedio.TELEFONO, "");
    private final MedioContacto unEmail = new MedioContacto(TipoMedio.EMAIL, "");
    private final MedioContacto otraEmail = new MedioContacto(TipoMedio.EMAIL, "");

    @Test
    @DisplayName("TEST: Es posible agregar varios mails a una entidad")
    public void agregarMails() {
        EntidadBeneficiaria unaEntidad = new EntidadBeneficiaria("", unaDireccion, unTelefono);
        unaEntidad.agregarEmails(unEmail, otraEmail);

        assertEquals(2, unaEntidad.getMails().size());
        assertEquals(3, unaEntidad.getMediosContacto().size());
        assertSame(unTelefono, unaEntidad.getTelefono());
    }

}
