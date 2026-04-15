package ar.edu.utn.frba.repository.RepositorioDonantes;

import ar.edu.utn.frba.domain.donante.Donante;

import java.util.ArrayList;
import java.util.List;

public class RepositorioDonantes {

    private List<Donante> donantes = new ArrayList<>();

    public RepositorioDonantes() {
        DonantePersona d1 = new DonantePersona();
        DonantePersona d2 = new DonantePersona();

        donantes.add(d1);
        donantes.add(d2);
    }
}