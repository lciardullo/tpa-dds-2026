package ar.edu.utn.frba.service;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PerfilesPortalService {
    public record Perfil(String id, String nombre, String email, String documento, String telefono) {}
    public record DatosDonante(java.util.UUID id, String nombre, String email, String documento) {}
    public record DatosEntidad(Long id, String nombre, String email, String telefono) {}

    private final EntityManager datos;

    public PerfilesPortalService(EntityManager datos) {
        this.datos = datos;
    }

    public Perfil donante(String email) {
        var filas = datos.createQuery("""
                select new ar.edu.utn.frba.service.PerfilesPortalService$DatosDonante(
                    d.id, coalesce(concat(p.nombre, ' ', p.apellido), d.nombre), min(m.valor), p.numeroDocumento)
                from Donante d left join DonantePersona p on p.donante = d
                join d.mediosContacto m
                where m.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL and lower(m.valor) = lower(:email)
                group by d.id, p.nombre, p.apellido, d.nombre, p.numeroDocumento
                """, DatosDonante.class).setParameter("email", email.strip()).setMaxResults(2).getResultList();
        if (filas.size() != 1) return null;
        var fila = filas.getFirst();
        return new Perfil(fila.id().toString(), fila.nombre(), fila.email(), fila.documento(), null);
    }

    public Perfil entidad(String email) {
        var filas = datos.createQuery("""
                select new ar.edu.utn.frba.service.PerfilesPortalService$DatosEntidad(
                    e.id, e.razonSocial, min(m.valor), min(t.valor))
                from EntidadBeneficiaria e join e.mediosContacto m
                left join e.mediosContacto t on t.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.TELEFONO
                where m.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL and lower(m.valor) = lower(:email)
                group by e.id, e.razonSocial
                """, DatosEntidad.class).setParameter("email", email.strip()).setMaxResults(2).getResultList();
        if (filas.size() != 1) return null;
        var fila = filas.getFirst();
        return new Perfil(fila.id().toString(), fila.nombre(), fila.email(), null, fila.telefono());
    }
}
