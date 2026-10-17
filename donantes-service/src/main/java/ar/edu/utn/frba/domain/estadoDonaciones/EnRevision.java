package ar.edu.utn.frba.domain.estadoDonaciones;

import java.util.List;

public class EnRevision extends EstadoDonacion {
    public EnRevision() {
        this.nombre = "En Revisión";
        this.estadosFuturos = List.of(EnDeposito.class, Asignada.class, Entregada.class);
    }
}
