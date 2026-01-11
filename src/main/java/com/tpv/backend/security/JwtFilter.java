package com.tpv.backend.security;

import com.tpv.backend.utils.AppConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final SecretKey secretKey;

    @Autowired
    public JwtFilter(@Qualifier("jwtSecretKey") SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Intentamos leer la cabecera "Authorization"
        String authHeader = request.getHeader(AppConstants.Security.AUTH_HEADER);

        if (authHeader != null && authHeader.startsWith(AppConstants.Security.TOKEN_PREFIX)) {
            String token = authHeader.substring(AppConstants.Security.TOKEN_PREFIX.length()); // Quitamos el prefijo "Bearer "

            try {
                // Validamos el token
                Claims claims = Jwts.parser()
                        .verifyWith(secretKey)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                // Extraemos usuario y rol
                String email = claims.getSubject();
                String role = claims.get(AppConstants.Security.CLAIM_ROLE, String.class);

                // Si esta correcto, autenticamos al usuario en Spring Security
                if (email != null) {
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority(AppConstants.Security.ROLE_PREFIX + role))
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