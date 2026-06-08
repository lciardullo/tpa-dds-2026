package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import lombok.Getter;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
@Getter
public abstract class EstadoDonacion {
    String nombre;
    List<Class<? extends EstadoDonacion>> estadosFuturos = new ArrayList<>();;

    public void validarTransicion(@NonNull EstadoDonacion nuevoEstado) {
        if (!estadosFuturos.contains(nuevoEstado.getClass())) {
            throw new IllegalStateException("Transición inválida desde " + this.nombre + " hacia " + nuevoEstado.getNombre());
        }
    }
}