package ar.edu.utn.frba.domain.notificacion;

public class Destinatario {

    private String nombre;
    private String mail;
    private String telefono;

    public Destinatario(String nombre, String mail, String telefono) {
        this.nombre = nombre;
        this.mail = mail;
        this.telefono = telefono;
    }
}
