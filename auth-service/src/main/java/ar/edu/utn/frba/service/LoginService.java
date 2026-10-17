package ar.edu.utn.frba.service;

import ar.edu.utn.frba.controller.AuthController.UserRolesPermissionsResponse;
import ar.edu.utn.frba.entities.Usuario;
import ar.edu.utn.frba.repository.UsuariosRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    private final UsuariosRepository usuariosRepository;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginService(UsuariosRepository usuariosRepository, JwtUtil jwtUtil, RefreshTokenService refreshTokenService) {
        this.usuariosRepository = usuariosRepository;
        this.jwtUtil = jwtUtil;
        this.refreshTokenService = refreshTokenService;
    }

    public Usuario autenticarUsuario(String username, String password) {
        Usuario usuario = buscarUsuario(username);
        if (!passwordEncoder.matches(password, usuario.getContrasenia())) {
            throw new IllegalArgumentException("Usuario o contraseña inválidos");
        }
        return usuario;
    }

    public String generarAccessToken(Usuario usuario) { return jwtUtil.generarAccessToken(usuario); }
    public String generarRefreshToken(String username) { return refreshTokenService.generarPara(username); }
    public String generarAccessTokenPorUsername(String username) { return jwtUtil.generarAccessToken(buscarUsuario(username)); }

    public UserRolesPermissionsResponse obtenerRolesYPermisosUsuario(String username) {
        Usuario usuario = buscarUsuario(username);
        var permisos = usuario.getRoles().stream()
                .flatMap(rol -> rol.getPermisos().stream())
                .distinct()
                .toList();
        return new UserRolesPermissionsResponse(usuario.getNombreDeUsuario(), usuario.getRoles(), permisos);
    }

    private Usuario buscarUsuario(String username) {
        return usuariosRepository.findByNombreDeUsuario(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }
}
