package ar.edu.utn.frba.frontend.dto;

public record AltaEntidadForm(String razonSocial, String email, String telefono,
                              String calle, String numero, String ciudad, String provincia,
                              String password, String passwordConfirmacion) {
    public AltaEntidadForm sinCredenciales() {
        return new AltaEntidadForm(razonSocial, email, telefono, calle, numero, ciudad, provincia, null, null);
    }
    @Override public String toString() { return "AltaEntidadForm[sin credenciales]"; }
}
