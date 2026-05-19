package ar.edu.utn.frba.domain.insignia;

import ar.edu.utn.frba.domain.enumeracion.EstadoPublicacion;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PublicacionInsignia {

    private Long id;
    private String textoDescriptivo;
    private String imagenGeneradaUrl;
    private String redSocial;
    private EstadoPublicacion estado;
    private LocalDateTime creadaEn;
    private LocalDateTime publicadaEn;

    public void marcarProcesando() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }

    public void marcarPublicada() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }

    public void marcarFallida() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }
}
