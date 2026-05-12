package ar.edu.utn.frba.repositories.donacion.Interface;

import ar.edu.utn.frba.domain.donacion.Donacion;

import java.util.List;
import java.util.Optional;

public interface DonacionRepository {

    List<Donacion> findAll();

    Optional<Donacion> findById(Long id);

    Donacion save(Donacion donacion);

    void delete(Donacion donacion);
}