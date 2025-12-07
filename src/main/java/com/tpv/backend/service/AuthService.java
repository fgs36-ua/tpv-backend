package com.tpv.backend.service;

import com.tpv.backend.dto.AuthResponse;
import com.tpv.backend.dto.LoginRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TechnicianRepository;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private MerchantRepository merchantRepository;
    @Autowired
    private TechnicianRepository technicianRepository;

    // Generamos una clave segura compatible con HS256 automáticamente
    public static final SecretKey SECRET_KEY = Jwts.SIG.HS256.key().build();

    // --- REGISTRO DE COMERCIO ---
    public Merchant registerMerchant(Merchant merchant) {
        merchant.setApiKeyPublic("pk_" + UUID.randomUUID().toString().substring(0, 8));
        merchant.setApiKeySecret("sk_" + UUID.randomUUID().toString());
        merchant.setPlanType("PREMIUM");
        merchant.setStatus(Merchant.MerchantStatus.PENDING);
        // Aquí deberíamos encriptar la contraseña en un entorno real
        return merchantRepository.save(merchant);
    }

    // --- LOGIN UNIFICADO ---
    public AuthResponse login(LoginRequest request) {
        // 1. ¿Es Técnico?
        Optional<Technician> tech = technicianRepository.findByEmail(request.getEmail());
        if (tech.isPresent() && tech.get().getPasswordHash().equals(request.getPassword())) {
            return generateToken(tech.get().getId(), tech.get().getEmail(), tech.get().getRole().toString());
        }

        // 2. ¿Es Comercio?
        Optional<Merchant> merch = merchantRepository.findByContactEmail(request.getEmail());
        if (merch.isPresent() && merch.get().getPasswordHash().equals(request.getPassword())) {
            return generateToken(merch.get().getId(), merch.get().getContactEmail(), "MERCHANT");
        }

        throw new RuntimeException("Credenciales inválidas");
    }

    // --- GENERAR TOKEN (Sintaxis 0.13.0) ---
    private AuthResponse generateToken(Integer userId, String email, String role) {
        String token = Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // 24 horas
                .signWith(SECRET_KEY) // Firmamos con la clave generada arriba
                .compact();

        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setRole(role);
        response.setUserId(userId);
        return response;
    }
}