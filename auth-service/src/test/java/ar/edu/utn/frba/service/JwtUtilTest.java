package ar.edu.utn.frba.service;

import ar.edu.utn.frba.entities.Permiso;
import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.entities.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {
    private static final String SECRET = "clave-de-prueba-segura-de-mas-de-treinta-y-dos-caracteres";

    @Test
    void generaUnAccessTokenConRolesYPermisos() {
        Permiso permiso = new Permiso();
        permiso.setNombre("GESTIONAR_DONACIONES");
        Rol rol = new Rol();
        rol.setNombre("DONANTE");
        rol.agregarPermiso(permiso);
        Usuario usuario = new Usuario();
        usuario.setNombreDeUsuario("ada");
        usuario.agregarRol(rol);

        var jwtUtil = new JwtUtil(SECRET);
        var claims = jwtUtil.parsearClaims(jwtUtil.generarAccessToken(usuario));

        assertThat(claims.getSubject()).isEqualTo("ada");
        assertThat(claims.get(JwtUtil.CLAIM_ROLES, java.util.List.class)).containsExactly("DONANTE");
        assertThat(claims.get(JwtUtil.CLAIM_PERMISOS, java.util.List.class)).containsExactly("GESTIONAR_DONACIONES");
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
    }

    @Test
    void generaUnRefreshTokenSinRolesYConTipoRefresh() {
        var jwtUtil = new JwtUtil(SECRET);
        var claims = jwtUtil.parsearClaims(jwtUtil.generarRefreshToken("ada"));

        assertThat(claims.getSubject()).isEqualTo("ada");
        assertThat(claims.get(JwtUtil.CLAIM_TYPE)).isEqualTo(JwtUtil.TYPE_REFRESH);
        assertThat(claims.get(JwtUtil.CLAIM_ROLES)).isNull();
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
    }
}
