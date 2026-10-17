package ar.edu.utn.frba.filter;

import ar.edu.utn.frba.service.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    public JwtAuthenticationFilter(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                var claims = jwtUtil.parsearClaims(header.substring(7));
                if (!JwtUtil.TYPE_ACCESS.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido");
                    return;
                }
                var authorities = new ArrayList<SimpleGrantedAuthority>();
                var roles = claims.get(JwtUtil.CLAIM_ROLES, java.util.List.class);
                if (roles != null) roles.forEach(rol -> authorities.add(new SimpleGrantedAuthority("ROLE_" + rol)));
                var permisos = claims.get(JwtUtil.CLAIM_PERMISOS, java.util.List.class);
                if (permisos != null) permisos.forEach(p -> authorities.add(new SimpleGrantedAuthority(String.valueOf(p))));
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities));
            } catch (Exception exception) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().equals("/api/auth")
                || request.getRequestURI().equals("/api/auth/refresh")
                || request.getRequestURI().equals("/api/auth/logout")
                || request.getRequestURI().equals("/api/auth/password");
    }
}
