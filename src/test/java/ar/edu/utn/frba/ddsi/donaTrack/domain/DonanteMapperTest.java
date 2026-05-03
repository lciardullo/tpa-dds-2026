package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;
import ar.edu.utn.frba.domain.importador.DonanteMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DonanteMapperTest {

    private final DonanteMapper mapper = new DonanteMapper();

    @Test
    void deberiaMapearHumana() {
        String[] fila = {
                "HUMANA",
                "DNI",
                "28456905",
                "Ana Navarro",
                "ananavarro3658@yahoo.com",
                "+54 11 5181-9600"
        };

        Donante resultado = mapper.mapear(fila);

        assertInstanceOf(DonantePersona.class, resultado);
    }

    @Test
    void deberiaMapearJuridica() {
        String[] fila = {
                "JURIDICA",
                "CUIT",
                "30700000000",
                "ACME SA",
                "empresa@mail.com",
                "+54 11 4444-5555"
        };

        Donante resultado = mapper.mapear(fila);

        assertInstanceOf(DonantePersonaJuridica.class, resultado);
    }
}
