package ar.edu.utn.frba.domain.categoria;

public class SubCategoria {
    private String nombre;
    private Boolean requiereEstado;
    private Boolean esPerecedero;

    public SubCategoria(String nombre, Boolean requiereEstado, Boolean esPerecedero) {
        this.nombre = nombre;
        this.requiereEstado = requiereEstado;
        this.esPerecedero = esPerecedero;
    }
<<<<<<< Updated upstream
    public String getNombre() {
        return nombre;
    }

    public Boolean getRequiereEstado() {
        return requiereEstado;
    }

    public Boolean getEsPerecedero() {
        return esPerecedero;
    }
}

=======

    public String getNombre() { return nombre; }
    public Boolean getRequiereEstado() { return requiereEstado; }
    public Boolean getEsPerecedero() { return esPerecedero; }
}
>>>>>>> Stashed changes
