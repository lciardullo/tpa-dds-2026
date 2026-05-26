package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.domain.mision.Mision;

import java.util.List;

public interface MisionRepository {

    Mision save(Mision mision);

    List<Mision> findAll();
}
