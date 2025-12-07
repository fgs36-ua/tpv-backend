package com.tpv.backend.service;

import com.tpv.backend.dto.AuthResponse;
import com.tpv.backend.dto.LoginRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.PasswordResetToken;
import com.tpv.backend.entity.Plan;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.PasswordResetTokenRepository;
import com.tpv.backend.repository.PlanRepository;
import com.tpv.backend.repository.TechnicianRepository;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private MerchantRepository merchantRepository;
    @Autowired
    private TechnicianRepository technicianRepository;
    @Autowired
    private PlanRepository planRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private PasswordResetTokenRepository tokenRepository;
    @Autowired
    private EmailService emailService;

    @Value("${frontend.url}")
    private String frontendUrl;
    // ----------------------------------------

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

    // 1. SOLICITAR CAMBIO (Genera token y manda email)
    public void forgotPassword(String email) {
        // Buscamos si existe en Técnicos o Comercios
        Optional<Technician> tech = technicianRepository.findByEmail(email);
        Optional<Merchant> merch = merchantRepository.findByContactEmail(email);

        if (tech.isEmpty() && merch.isEmpty()) {
            return; // Por seguridad, no decimos si el email existe o no
        }

        // Crear Token
        String tokenStr = UUID.randomUUID().toString();
        PasswordResetToken tokenEntity = new PasswordResetToken();
        tokenEntity.setToken(tokenStr);
        tokenEntity.setEmail(email);
        tokenEntity.setExpiryDate(LocalDateTime.now().plusHours(1)); // Caduca en 1 hora

        if (tech.isPresent()) tokenEntity.setUserType(PasswordResetToken.UserType.TECHNICIAN);
        else tokenEntity.setUserType(PasswordResetToken.UserType.MERCHANT);

        tokenRepository.save(tokenEntity);

        // Enviar Email
        String link = frontendUrl + "/reset-password?token=" + tokenStr;
        String body = "Hola,\n\nHas solicitado restablecer tu contraseña.\nPincha aquí: " + link;
        emailService.sendEmail(email, "Recuperación de Contraseña - TPV", body);
    }

    // 2. EJECUTAR CAMBIO (Recibe token y nueva pass)
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("El token ha caducado");
        }

        String encodedPass = passwordEncoder.encode(newPassword);

        if (resetToken.getUserType() == PasswordResetToken.UserType.TECHNICIAN) {
            Technician tech = technicianRepository.findByEmail(resetToken.getEmail()).get();
            tech.setPasswordHash(encodedPass);
            technicianRepository.save(tech);
        } else {
            Merchant merch = merchantRepository.findByContactEmail(resetToken.getEmail()).get();
            merch.setPasswordHash(encodedPass);
            merchantRepository.save(merch);
        }

        // Borrar el token usado
        tokenRepository.delete(resetToken);
    }
}