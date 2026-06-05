package ar.edu.utn.frba.domain.estadoDonaciones;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

import java.util.Arrays;
import java.util.List;

public class EnDeposito extends EstadoDonacion {

    public EnDeposito() {
        this.nombre = "En Depósito";
        this.estadosFuturos = Arrays.asList(new Asignada(), new Vencida());
    }
}
