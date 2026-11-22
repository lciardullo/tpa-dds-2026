package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class DonacionRepositoryImp implements DonacionRepository {

    @Override
    public org.springframework.data.domain.Slice<DonacionSegmentada> paginaPortal(java.util.UUID donanteId, Long entidadId,
            String estado, String categoria, List<String> subcategorias, String buscar,
            org.springframework.data.domain.Pageable pagina) {
        return donacionSegmentadaJpaRepository.paginaPortal(donanteId, entidadId, estado, categoria,
                subcategorias.isEmpty(), subcategorias.isEmpty() ? List.of("") : subcategorias, buscar, pagina);
    }

    private final DonacionJpaRepository donacionJpaRepository;
    private final DonacionSegmentadaJpaRepository donacionSegmentadaJpaRepository;
    private final BienDonadoJpaRepository bienDonadoJpaRepository;

    public DonacionRepositoryImp(DonacionJpaRepository donacionJpaRepository,
                                 DonacionSegmentadaJpaRepository donacionSegmentadaJpaRepository,
                                 BienDonadoJpaRepository bienDonadoJpaRepository) {
        this.donacionJpaRepository = donacionJpaRepository;
        this.donacionSegmentadaJpaRepository = donacionSegmentadaJpaRepository;
        this.bienDonadoJpaRepository = bienDonadoJpaRepository;
    }

    @Override
    public List<Donacion> findAll() {
        return donacionJpaRepository.findAll();
    }

    @Override
    public Optional<Donacion> findById(Long id) {
        return donacionJpaRepository.findById(id);
    }

    @Override
    public Donacion save(Donacion donacion) {
        return donacionJpaRepository.save(donacion);
    }

    @Override
    public Optional<DonacionSegmentada> findSegmentadaById(Long id) {
        return donacionSegmentadaJpaRepository.findById(id);
    }

    @Override
    public Optional<DonacionSegmentada> findSegmentadaParaActualizar(Long id) {
        return donacionSegmentadaJpaRepository.findParaActualizar(id);
    }

    @Override
    public List<DonacionSegmentada> saveSegmentadas(Donacion donacion, List<DonacionSegmentada> segmentadas) {
        List<DonacionSegmentada> guardadas = donacionSegmentadaJpaRepository.saveAll(segmentadas);
        bienDonadoJpaRepository.saveAllAndFlush(donacion.getBienesDonados());
        Set<Long> idsGuardados = guardadas.stream().map(DonacionSegmentada::getId).collect(java.util.stream.Collectors.toSet());
        List<DonacionSegmentada> anteriores = donacionSegmentadaJpaRepository.findByDonacion_Id(donacion.getId())
                .stream()
                .filter(segmentada -> !idsGuardados.contains(segmentada.getId()))
                .toList();
        donacionSegmentadaJpaRepository.deleteAll(anteriores);
        return guardadas;
    }

    @Override
    public void saveSegmentadaIndividual(DonacionSegmentada donacionSegmentada){
        donacionSegmentadaJpaRepository.save(donacionSegmentada);
    }

    @Override
    public void deleteSegmentadasByDonacionId(Long donacionId) {
        donacionSegmentadaJpaRepository.deleteByDonacion_Id(donacionId);
    }

    @Override
    public void delete(Donacion donacion) {
        bienDonadoJpaRepository.deleteAll(donacion.getBienesDonados());
        bienDonadoJpaRepository.flush();
        deleteSegmentadasByDonacionId(donacion.getId());
        donacionJpaRepository.delete(donacion);
    }

    @Override
    public List<DonacionSegmentada>  obtenerDonacionesSegmentadas(){
        return donacionSegmentadaJpaRepository.findAll();
    }


    @Override
    public List<DonacionSegmentada> buscarSegmentadas(java.util.UUID donanteId, String estado,
            String categoria, String subcategoria, java.time.LocalDateTime desde,
            java.time.LocalDateTime hastaExclusivo, int pagina, int tamanio) {
        return donacionSegmentadaJpaRepository.buscarFiltradas(donanteId, estado, categoria,
                subcategoria, desde, hastaExclusivo,
                org.springframework.data.domain.PageRequest.of(pagina, tamanio));
    }

    @Override
    public List<DonacionSegmentada>  buscarPorEstado(EstadoDonacion estado){
        return obtenerDonacionesSegmentadas().stream()
                .filter(donacion -> donacion.getEstadoActual().getClass().equals(estado.getClass()))
                .toList();
    }
}
