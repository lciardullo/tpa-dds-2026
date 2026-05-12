package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.domain.entidad.NecesidadExtraordinaria;
import ar.edu.utn.frba.domain.entidad.NecesidadRecurrente;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class EntidadBeneficiariaTest {
    private final SubCategoria unaSubCategoria = new SubCategoria("", false, false);

    private final Necesidad unaNecesidadExtraordinaria = new NecesidadExtraordinaria(unaSubCategoria, "", 0.0);
    private final Necesidad unaNecesidadRecurrente = new NecesidadRecurrente(unaSubCategoria, "", 0.0, Frecuencia.SEMANAL);

    private final Direccion unaDireccion = new Direccion("", "", "", "");
    private final MedioContacto unTelefono = new MedioContacto(TipoMedio.TELEFONO, "");
    private final MedioContacto unEmail = new MedioContacto(TipoMedio.EMAIL, "");
    private final MedioContacto otraEmail = new MedioContacto(TipoMedio.EMAIL, "");

    @Test
    @DisplayName("TEST: Es posible agregar un mail a una entidad")
    public void agregarEmail() {
        EntidadBeneficiaria unaEntidad = new EntidadBeneficiaria("", unaDireccion, unTelefono);
        unaEntidad.agregarEmails(unEmail);

        Assertions.assertFalse(unaEntidad.getMails().isEmpty());
    }

    @Test
    @DisplayName("TEST: Es posible agregar varios mails a una entidad")
    public void agregarMails() {
        EntidadBeneficiaria unaEntidad = new EntidadBeneficiaria("", unaDireccion, unTelefono);
        unaEntidad.agregarEmails(unEmail, otraEmail);

        assertEquals(2, unaEntidad.getMails().size());
    }

    @Test
    @DisplayName("TEST: Es posible agregar una necesidad extraordinaria a una entidad")
    public void agregarNecesidadExtraordinaria() {
        EntidadBeneficiaria unaEntidad = new EntidadBeneficiaria("", unaDireccion, unTelefono);
        unaEntidad.agregarNecesidades(unaNecesidadExtraordinaria);

        Assertions.assertFalse(unaEntidad.getNecesidades().isEmpty());
    }

    @Test
    @DisplayName("TEST: Es posible agregar una necesidad recurrente a una entidad")
    public void agregarNecesidadRecurrente() {
        EntidadBeneficiaria unaEntidad = new EntidadBeneficiaria("", unaDireccion, unTelefono);
        unaEntidad.agregarNecesidades(unaNecesidadRecurrente);

        Assertions.assertFalse(unaEntidad.getNecesidades().isEmpty());
    }

    @Test
    @DisplayName("TEST: Es posible agregar varias necesidades a una entidad")
    public void agregarVariasNecesidades() {
        EntidadBeneficiaria unaEntidad = new EntidadBeneficiaria("", unaDireccion, unTelefono);
        unaEntidad.agregarNecesidades(unaNecesidadExtraordinaria, unaNecesidadRecurrente);

        Assertions.assertEquals(2, unaEntidad.getNecesidades().size());
    }
}
