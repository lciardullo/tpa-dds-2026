package ar.edu.utn.frba.domain.usuario;

public class Usuario {

    private String email;
    private Boolean activo;

    public Usuario(String email, Boolean activo) {
        this.email = email;
        this.activo = activo;
    }

    public void darBajaUsuario() {
    }
}
