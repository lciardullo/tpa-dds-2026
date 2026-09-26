package ar.edu.utn.frba.service;

import ar.edu.utn.frba.entities.RefreshToken;
import ar.edu.utn.frba.repository.RefreshTokensRepository;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RefreshTokenServiceTest {
    private static final String SECRET = "clave-de-prueba-segura-de-mas-de-treinta-y-dos-caracteres";

    @Test
    void rotaElRefreshTokenYRevocaElAnterior() {
        JwtUtil jwtUtil = new JwtUtil(SECRET);
        RefreshTokensRepository repository = mock(RefreshTokensRepository.class);
        RefreshTokenService service = new RefreshTokenService(repository, jwtUtil);
        String anterior = jwtUtil.generarRefreshToken("ada", "token-anterior");
        RefreshToken registro = new RefreshToken("token-anterior", "ada", Instant.now().plusSeconds(3600));
        when(repository.findByTokenIdAndRevocadoFalse("token-anterior")).thenReturn(Optional.of(registro));
        when(repository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var rotado = service.rotar(anterior);
        Claims claimsNuevo = jwtUtil.parsearClaims(rotado.refreshToken());

        assertThat(registro.isRevocado()).isTrue();
        assertThat(rotado.username()).isEqualTo("ada");
        assertThat(claimsNuevo.getId()).isNotEqualTo("token-anterior");
    }

    @Test
    void rechazaUnRefreshTokenPreviamenteRevocado() {
        JwtUtil jwtUtil = new JwtUtil(SECRET);
        RefreshTokensRepository repository = mock(RefreshTokensRepository.class);
        RefreshTokenService service = new RefreshTokenService(repository, jwtUtil);
        String token = jwtUtil.generarRefreshToken("ada", "token-revocado");
        when(repository.findByTokenIdAndRevocadoFalse("token-revocado")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.rotar(token))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
