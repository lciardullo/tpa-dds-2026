package ar.edu.utn.frba.service;

import ar.edu.utn.frba.entities.RefreshToken;
import ar.edu.utn.frba.repository.RefreshTokensRepository;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    private final RefreshTokensRepository refreshTokensRepository;
    private final JwtUtil jwtUtil;

    public RefreshTokenService(RefreshTokensRepository refreshTokensRepository, JwtUtil jwtUtil) {
        this.refreshTokensRepository = refreshTokensRepository;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public String generarPara(String username) {
        String tokenId = UUID.randomUUID().toString();
        String token = jwtUtil.generarRefreshToken(username, tokenId);
        Claims claims = jwtUtil.parsearClaims(token);
        refreshTokensRepository.save(new RefreshToken(tokenId, username, claims.getExpiration().toInstant()));
        return token;
    }

    @Transactional
    public RefreshTokenRotado rotar(String token) {
        Claims claims = validarRefreshToken(token);
        RefreshToken registro = buscarRegistroActivo(claims);
        registro.revocar();
        return new RefreshTokenRotado(claims.getSubject(), generarPara(claims.getSubject()));
    }

    @Transactional
    public void revocar(String token) {
        RefreshToken registro = buscarRegistroActivo(validarRefreshToken(token));
        registro.revocar();
    }

    private Claims validarRefreshToken(String token) {
        Claims claims = jwtUtil.parsearClaims(token);
        if (!JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE)) || claims.getId() == null) {
            throw new IllegalArgumentException("Refresh token inválido");
        }
        return claims;
    }

    private RefreshToken buscarRegistroActivo(Claims claims) {
        RefreshToken registro = refreshTokensRepository.findByTokenIdAndRevocadoFalse(claims.getId())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token revocado o inexistente"));
        if (!registro.getUsername().equals(claims.getSubject()) || registro.getExpiraEn().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Refresh token inválido");
        }
        return registro;
    }

    public record RefreshTokenRotado(String username, String refreshToken) { }
}
