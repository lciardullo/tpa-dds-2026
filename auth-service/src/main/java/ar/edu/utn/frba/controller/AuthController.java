package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.entities.Permiso;
import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.service.LoginService;
import ar.edu.utn.frba.service.LoginRateLimiter;
import ar.edu.utn.frba.service.CambioPasswordService;
import ar.edu.utn.frba.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final LoginService loginService;
    private final RefreshTokenService refreshTokenService;
    private final LoginRateLimiter loginRateLimiter;
    private final CambioPasswordService cambioPasswordService;

    @PostMapping("/password")
    @FlowLog(event = "account.password.changed", value = "Contraseña actualizada")
    public ResponseEntity<?> cambiarPassword(@RequestBody CambioPasswordRequest datos, HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        if (!loginRateLimiter.permite(ip)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        try {
            cambioPasswordService.cambiar(datos.email(), datos.passwordActual(), datos.passwordNueva(), datos.confirmacion());
            loginRateLimiter.registrarExito(ip);
            return ResponseEntity.noContent().build();
        } catch (BadCredentialsException exception) {
            loginRateLimiter.registrarFallo(ip);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("mensaje", exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", exception.getMessage()));
        }
    }

    public record CambioPasswordRequest(String email, String passwordActual, String passwordNueva, String confirmacion) { }

    @PostMapping
    @FlowLog(event = "session.opened", value = "Inicio de sesión confirmado")
    public ResponseEntity<AuthResponse> login(@RequestBody Map<String, String> credentials, HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        if (!loginRateLimiter.permite(ip)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        String username = credentials.get("username");
        String password = credentials.get("password");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Usuario usuario = loginService.autenticarUsuario(username, password);
            loginRateLimiter.registrarExito(ip);
            return ResponseEntity.ok(new AuthResponse(
                    loginService.generarAccessToken(usuario),
                    loginService.generarRefreshToken(username)));
        } catch (IllegalArgumentException exception) {
            loginRateLimiter.registrarFallo(ip);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        try {
            var rotated = refreshTokenService.rotar(request.refreshToken());
            return ResponseEntity.ok(new TokenResponse(
                    loginService.generarAccessTokenPorUsername(rotated.username()), rotated.refreshToken()));
        } catch (Exception exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/logout")
    @FlowLog(event = "session.closed", value = "Cierre de sesión confirmado")
    public ResponseEntity<Void> logout(@RequestBody RefreshRequest request) {
        try {
            refreshTokenService.revocar(request.refreshToken());
            return ResponseEntity.noContent().build();
        } catch (Exception exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/user/roles-permisos")
    public ResponseEntity<UserRolesPermissionsResponse> rolesYPermisos(Authentication authentication) {
        try {
            return ResponseEntity.ok(loginService.obtenerRolesYPermisosUsuario(authentication.getName()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.notFound().build();
        }
    }

    public record AuthResponse(String accessToken, String refreshToken) { }
    public record RefreshRequest(String refreshToken) { }
    public record TokenResponse(String accessToken, String refreshToken) { }
    public record UserRolesPermissionsResponse(String username, java.util.List<Rol> roles,
                                               java.util.List<Permiso> permisos) { }
}
