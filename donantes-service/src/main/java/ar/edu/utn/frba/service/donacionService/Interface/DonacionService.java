package ar.edu.utn.frba.service.donacionService.Interface;

import ar.edu.utn.frba.dtos.donacion.*;

import java.util.List;

public interface DonacionService {
    org.springframework.data.domain.Slice<DonacionSegmentadaVistaResponse> paginaPortal(java.util.UUID donanteId,
            Long entidadId, String estado, String categoria, List<String> subcategorias, String buscar,
            int pagina, int tamanio);
    List<DonacionSegmentadaVistaResponse> findSegmentadas();
    DonacionSegmentadaResponse findSegmentadaById(Long id);
    List<DonacionResponse> findAll();

    DonacionResponse findById(Long id);

    List<DonacionSegmentadaResponse> create(DonacionCreateRequest request);

    DonacionResponse update(DonacionUpdateRequest request);

    void deleteById(Long id);

    void marcarListaParaEntregar (Long id);

    void marcarEnTraslado(Long id);

    void marcarEntregada(Long id);

    void marcarVencida(Long id);
    void actualizarFoto(Long id, String fotoUrl);

    void marcarEntregaFallida(Long id);

    void marcarEnDeposito(Long id);

    void replanificar(Long id);

    List<DonacionAsignadaResponse> findSegmentadasAsignadas();
}
