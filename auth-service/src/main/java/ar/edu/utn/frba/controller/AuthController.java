package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.entities.Permiso;
import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.service.JwtUtil;
import ar.edu.utn.frba.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final LoginService loginService;
    private final JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<AuthResponse> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Usuario usuario = loginService.autenticarUsuario(username, password);
            return ResponseEntity.ok(new AuthResponse(
                    loginService.generarAccessToken(usuario),
                    loginService.generarRefreshToken(username)));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        try {
            var claims = jwtUtil.parsearClaims(request.refreshToken());
            if (!JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
                return ResponseEntity.badRequest().build();
            }
            String username = claims.getSubject();
            return ResponseEntity.ok(new TokenResponse(
                    loginService.generarAccessTokenPorUsername(username), request.refreshToken()));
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
