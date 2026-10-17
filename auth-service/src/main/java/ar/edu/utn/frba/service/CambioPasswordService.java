package ar.edu.utn.frba.service;

import ar.edu.utn.frba.repository.RefreshTokensRepository;
import ar.edu.utn.frba.repository.UsuariosRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class CambioPasswordService {
    private final UsuariosRepository usuarios;
    private final RefreshTokensRepository refreshTokens;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Transactional
    public void cambiar(String email, String passwordActual, String passwordNueva, String confirmacion) {
        if (email == null || !email.strip().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
                || passwordActual == null || passwordActual.isBlank()) {
            throw new IllegalArgumentException("Ingresá tu correo y la contraseña actual.");
        }
        if (passwordNueva == null || passwordNueva.isBlank() || passwordNueva.length() < 12
                || passwordNueva.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos 12 caracteres y hasta 72 bytes.");
        }
        if (!passwordNueva.equals(confirmacion)) {
            throw new IllegalArgumentException("La nueva contraseña y su confirmación no coinciden.");
        }
        var usuario = usuarios.buscarParaCambiarPassword(email.strip())
                .orElseThrow(() -> new BadCredentialsException("Correo o contraseña actual incorrectos."));
        if (!encoder.matches(passwordActual, usuario.getContrasenia())) {
            throw new BadCredentialsException("Correo o contraseña actual incorrectos.");
        }
        if (encoder.matches(passwordNueva, usuario.getContrasenia())) {
            throw new IllegalArgumentException("La nueva contraseña debe ser distinta de la actual.");
        }
        usuario.setContrasenia(encoder.encode(passwordNueva));
        usuarios.save(usuario);
        refreshTokens.revocarPorUsername(usuario.getNombreDeUsuario());
    }
}
