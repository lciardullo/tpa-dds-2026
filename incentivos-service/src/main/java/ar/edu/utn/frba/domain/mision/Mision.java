package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.TipoMision;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Mision {

    private Long id;
    private String nombre;
    private String descripcion;
    private CategoriaDonante categoria;
    private TipoMision tipo;
    private int orden;
    private int objetivo;
    private Boolean activa;

    public void evaluarProgreso(DonacionProcesada donacion) {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }
}
