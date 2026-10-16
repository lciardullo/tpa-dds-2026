package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.exceptions.BusinessException;
import lombok.Getter;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
@Getter
public abstract class EstadoDonacion {
    String nombre;
    List<Class<? extends EstadoDonacion>> estadosFuturos = new ArrayList<>();

    public void validarTransicion(@NonNull EstadoDonacion nuevoEstado) {
        if (!estadosFuturos.contains(nuevoEstado.getClass())) {
            throw new BusinessException("Transición inválida desde " + this.nombre + " hacia " + nuevoEstado.getNombre());
        }
    }

    public static EstadoDonacion desdeNombre(String nombre) {
        return switch (nombre) {
            case "Asignada" -> new Asignada();
            case "Lista Para Entregar" -> new ListaParaEntregar();
            case "En Traslado" -> new EnTraslado();
            case "Entregada" -> new Entregada();
            case "En Revisión" -> new EnRevision();
            case "Entrega Fallida" -> new EntregaFallida();
            case "Vencida" -> new Vencida();
            case "En Depósito" -> new EnDeposito();
            default -> throw new IllegalArgumentException("Estado de donación desconocido: " + nombre);
        };
    }
}
