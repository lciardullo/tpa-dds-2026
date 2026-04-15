package ar.edu.utn.frba.domain.usuario;

public class Usuario {
    private String email;
    private boolean activo;

    public Usuario(String email){
        this.email = email;
        this.activo = true;
    }

    public void darBajaUsuario(){
        this.activo = false;
    }
}
