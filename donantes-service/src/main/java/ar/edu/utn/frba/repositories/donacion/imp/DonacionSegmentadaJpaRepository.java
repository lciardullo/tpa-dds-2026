package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface DonacionSegmentadaJpaRepository extends JpaRepository<DonacionSegmentada, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select d from DonacionSegmentada d where d.id = :id")
    java.util.Optional<DonacionSegmentada> findParaActualizar(Long id);
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {
            "donacion.donante", "subCategoria.categoria", "entidadBeneficiaria"})
    @org.springframework.data.jpa.repository.Query("""
        select d from DonacionSegmentada d
        where (:donanteId is null or d.donacion.donante.id = :donanteId)
          and (:categoria is null or lower(d.subCategoria.categoria.nombre) = lower(:categoria))
          and (:subcategoria is null or lower(d.subCategoria.nombre) = lower(:subcategoria))
          and (:desde is null or (select min(h.fechaHora) from HistorialDeEstado h
               where h.donacionSegmentada = d) >= :desde)
          and (:hastaExclusivo is null or (select min(h.fechaHora) from HistorialDeEstado h
               where h.donacionSegmentada = d) < :hastaExclusivo)
          and (:estado is null or exists (
               select h.id from HistorialDeEstado h where h.donacionSegmentada = d
                 and lower(h.estadoDonacionNombre) = lower(:estado)
                 and not exists (select siguiente.id from HistorialDeEstado siguiente
                     where siguiente.donacionSegmentada = d
                       and (siguiente.fechaHora > h.fechaHora
                         or (siguiente.fechaHora = h.fechaHora and siguiente.id > h.id)))))
        order by d.id asc
        """)
    List<DonacionSegmentada> buscarFiltradas(java.util.UUID donanteId, String estado,
            String categoria, String subcategoria, java.time.LocalDateTime desde,
            java.time.LocalDateTime hastaExclusivo, org.springframework.data.domain.Pageable pageable);

    void deleteByDonacion_Id(Long donacionId);

    List<DonacionSegmentada> findByDonacion_Id(Long donacionId);

    String FILTROS_PAGINA = """
        from DonacionSegmentada d
        join d.donacion.donante donante
        left join DonantePersona persona on persona.donante = donante
        left join d.entidadBeneficiaria entidad
        where (:donanteId is null or donante.id = :donanteId)
          and (:entidadId is null or entidad.id = :entidadId)
          and (:categoria is null or d.subCategoria.categoria.nombre = :categoria)
          and (:sinSubcategorias = true or d.subCategoria.nombre in :subcategorias)
          and (:buscar = '%%' or lower(coalesce(concat(persona.nombre, ' ', persona.apellido), donante.nombre)) like :buscar escape '!'
               or lower(entidad.razonSocial) like :buscar escape '!'
               or lower(d.subCategoria.nombre) like :buscar escape '!'
               or exists (select bien.id from BienDonado bien where bien.donacionSegmentada = d
                          and lower(bien.descripcion) like :buscar escape '!'))
          and (:estado is null or exists (
               select h.id from HistorialDeEstado h where h.donacionSegmentada = d
                 and h.estadoDonacionNombre = :estado
                 and not exists (select siguiente.id from HistorialDeEstado siguiente
                     where siguiente.donacionSegmentada = d
                       and (siguiente.fechaHora > h.fechaHora
                         or (siguiente.fechaHora = h.fechaHora and siguiente.id > h.id)))))
        """;

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {
            "donacion.donante", "subCategoria.categoria", "entidadBeneficiaria"})
    @org.springframework.data.jpa.repository.Query(
            value = "select d " + FILTROS_PAGINA + " order by d.id desc",
            countQuery = "select count(d) " + FILTROS_PAGINA)
    org.springframework.data.domain.Page<DonacionSegmentada> paginaPortal(java.util.UUID donanteId,
            Long entidadId, String estado, String categoria, boolean sinSubcategorias,
            List<String> subcategorias, String buscar, org.springframework.data.domain.Pageable pagina);
}
