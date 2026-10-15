package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.mision.ProgresoMision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProgresoMisionJpaRepository extends JpaRepository<ProgresoMision, Long> {
    @Modifying
    @Query(value = """
            insert into progreso_mision (donante_id, mision_id, valor_actual, objetivo, estado, fecha_inicio)
            select d.donante_id_interno, :misionId, 0, :objetivo, 'BLOQUEADA', null from donante d
            """, nativeQuery = true)
    int asignarAExistentes(@Param("misionId") Long misionId, @Param("objetivo") int objetivo);
}
