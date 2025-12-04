package com.tpv.backend.security;

import com.tpv.backend.service.AuthService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Intentamos leer la cabecera "Authorization"
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // Quitamos el prefijo "Bearer "

            try {
                // 2. Validamos el token (Sintaxis v0.13.0)
                Claims claims = Jwts.parser()
                        .verifyWith(AuthService.SECRET_KEY) // Usamos la clave pública del servicio
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                // 3. Extraemos usuario y rol
                String email = claims.getSubject();
                String role = claims.get("role", String.class);

                // 4. Si todo es correcto, autenticamos al usuario en Spring Security
                if (email != null) {
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                    );
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }

            } catch (Exception e) {
                // Si el token está caducado o es falso, simplemente no autenticamos
                System.out.println("Token inválido o expirado: " + e.getMessage());
            }
        }

        // Dejamos pasar la petición (si no se autenticó arriba, rebotará en el siguiente paso si la ruta es privada)
        filterChain.doFilter(request, response);
    }
}