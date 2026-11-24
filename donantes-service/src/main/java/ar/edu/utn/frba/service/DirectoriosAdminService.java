package ar.edu.utn.frba.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class DirectoriosAdminService {
    private final EntityManager datos;

    public DirectoriosAdminService(EntityManager datos) {
        this.datos = datos;
    }

    public record DonanteFila(UUID id, String nombre, String tipo, String email, Date ultimaInteraccion) {}
    public record EntidadFila(Long id, String nombre, String email, String ciudad) {}

    public Page<DonanteFila> donantes(String buscar, int numero, int tamanio) {
        String filtro = """
                from Donante d left join DonantePersona p on p.donante = d
                left join d.mediosContacto m on m.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL
                where lower(coalesce(concat(p.nombre, ' ', p.apellido), d.nombre)) like :filtro escape '!'
                   or exists (select c.id from Donante x join x.mediosContacto c
                       where x = d and c.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL
                         and lower(c.valor) like :filtro escape '!')
                """;
        var filas = datos.createQuery("""
                select new ar.edu.utn.frba.service.DirectoriosAdminService$DonanteFila(
                    d.id, coalesce(concat(p.nombre, ' ', p.apellido), d.nombre), cast(d.tipoDonante as String),
                    min(m.valor), d.UltimaInteraccion)
                """ + filtro + """
                group by d.id, p.nombre, p.apellido, d.nombre, d.tipoDonante, d.UltimaInteraccion
                order by lower(coalesce(concat(p.nombre, ' ', p.apellido), d.nombre)), d.id
                """, DonanteFila.class);
        return pagina(filas, "select count(distinct d.id) " + filtro, buscar, numero, tamanio);
    }

    public Page<EntidadFila> entidades(String buscar, int numero, int tamanio) {
        String filtro = """
                from EntidadBeneficiaria e left join e.direccion dir
                left join e.mediosContacto m on m.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL
                where lower(e.razonSocial) like :filtro escape '!'
                   or lower(dir.ciudad) like :filtro escape '!'
                   or exists (select c.id from EntidadBeneficiaria x join x.mediosContacto c
                       where x = e and c.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL
                         and lower(c.valor) like :filtro escape '!')
                """;
        var filas = datos.createQuery("""
                select new ar.edu.utn.frba.service.DirectoriosAdminService$EntidadFila(
                    e.id, e.razonSocial, min(m.valor), dir.ciudad)
                """ + filtro + """
                group by e.id, e.razonSocial, dir.ciudad
                order by lower(e.razonSocial), e.id
                """, EntidadFila.class);
        return pagina(filas, "select count(distinct e.id) " + filtro, buscar, numero, tamanio);
    }

    private <T> Page<T> pagina(TypedQuery<T> consulta, String conteo, String buscar, int numero, int tamanio) {
        var pagina = PageRequest.of(Math.max(0, numero), Math.clamp(tamanio, 1, 100));
        String filtro = "%" + buscar.strip().toLowerCase(java.util.Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        var filas = consulta.setParameter("filtro", filtro)
                .setFirstResult((int) Math.min(Integer.MAX_VALUE, pagina.getOffset()))
                .setMaxResults(pagina.getPageSize()).getResultList();
        return PageableExecutionUtils.getPage(filas, pagina,
                () -> datos.createQuery(conteo, Long.class).setParameter("filtro", filtro).getSingleResult());
    }
}
