package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.domain.PerfilIncentivosDonante;

import java.util.Optional;

public interface PerfilIncentivosRepository {

    Optional<PerfilIncentivosDonante>
    buscarPorDonanteId(Long donanteId);

    void guardar(PerfilIncentivosDonante perfil);
}