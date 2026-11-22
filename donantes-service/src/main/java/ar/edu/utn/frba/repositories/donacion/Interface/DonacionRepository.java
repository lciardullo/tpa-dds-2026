package ar.edu.utn.frba.repositories.donacion.Interface;

import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;

import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
    org.springframework.data.domain.Slice<DonacionSegmentada> paginaPortal(java.util.UUID donanteId,
            Long entidadId, String estado, String categoria, List<String> subcategorias, String buscar,
            org.springframework.data.domain.Pageable pagina);

    List<Donacion> findAll();

    Optional<Donacion> findById(Long id);

    Donacion save(Donacion donacion);

    Optional<DonacionSegmentada> findSegmentadaById(Long id);
    Optional<DonacionSegmentada> findSegmentadaParaActualizar(Long id);

    List<DonacionSegmentada> saveSegmentadas(Donacion donacion, List<DonacionSegmentada> donacionesSegmentadas);

    void deleteSegmentadasByDonacionId(Long donacionId);

    void delete(Donacion donacion);

    void saveSegmentadaIndividual(DonacionSegmentada donacionSegmentada);

    List<DonacionSegmentada>  obtenerDonacionesSegmentadas();

    List<DonacionSegmentada> buscarSegmentadas(java.util.UUID donanteId, String estado,
            String categoria, String subcategoria, java.time.LocalDateTime desde,
            java.time.LocalDateTime hastaExclusivo, int pagina, int tamanio);

    List<DonacionSegmentada> buscarPorEstado(EstadoDonacion estado);
}
