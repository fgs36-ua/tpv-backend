package com.tpv.backend.config;

import com.tpv.backend.security.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Desactivamos protección de cookies (no usamos)
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // No guardar sesión en memoria (usamos Token)

                .authorizeHttpRequests(auth -> auth
                        // 1. RUTAS PÚBLICAS (Entra cualquiera)
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html", "/api-docs/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll() // Login y Registro
                        .requestMatchers("/api/v1/payments/pay").permitAll() // La pasarela de pago debe ser pública para el comprador

                        // 2. RUTAS PRIVADAS (Requieren Token)
                        .anyRequest().authenticated()
                )

                // Añadimos nuestro filtro JWT antes del filtro de usuario/contraseña estándar
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}