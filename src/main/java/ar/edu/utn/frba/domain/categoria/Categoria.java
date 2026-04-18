package ar.edu.utn.frba.domain.categoria;

import java.util.List;

public class Categoria {

    private String nombre;
    private List<SubCategoria> subCategoria;

    public Categoria(String nombre, List<SubCategoria> subCategoria) {
        this.nombre = nombre;
        this.subCategoria = subCategoria;
    }

    public void agregarSubCategoria(SubCategoria subCategoria) {
    }
}
