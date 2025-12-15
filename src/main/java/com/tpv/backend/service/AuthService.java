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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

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

    public static final SecretKey SECRET_KEY = Jwts.SIG.HS256.key().build();

    // REGISTRO DE COMERCIO
    public Merchant registerMerchant(Merchant merchant) {
        merchant.setApiKeySecret("sk_" + UUID.randomUUID().toString());
        merchant.setStatus(Merchant.MerchantStatus.PENDING);

        Plan defaultPlan = planRepository.findByName(Plan.PlanType.PREMIUM)
                .orElseThrow(() -> new RuntimeException("Error crítico: El plan PREMIUM no existe."));

        merchant.setPlan(defaultPlan);
        merchant.setPasswordHash(passwordEncoder.encode(merchant.getPasswordHash()));

        Merchant savedMerchant = merchantRepository.save(merchant);

        try {
            List<Technician> admins = technicianRepository.findByRole(Technician.TechnicianRole.ADMIN);

            for (Technician admin : admins) {
                String subject = "Nuevo Registro: " + savedMerchant.getFiscalName();
                String body = "Hola " + admin.getFullName() + ",\n\n" +
                        "Se ha registrado un nuevo comercio en la plataforma:\n" +
                        "----------------------------------------------------\n" +
                        "Empresa: " + savedMerchant.getFiscalName() + "\n" +
                        "Email: " + savedMerchant.getContactEmail() + "\n" +
                        "Teléfono: " + savedMerchant.getPhone() + "\n" +
                        "----------------------------------------------------\n\n" +
                        "Entra al panel de administración para validarlo o bloquearlo.";

                emailService.sendEmail(admin.getEmail(), subject, body);
            }
        } catch (Exception e) {
            logger.error("Error notificando al admin: {}", e.getMessage());
        }

        return savedMerchant;
    }

    // LOGIN UNIFICADO
    public AuthResponse login(LoginRequest request) {

        // ¿Es Técnico?
        Optional<Technician> tech = technicianRepository.findByEmail(request.getEmail());
        if (tech.isPresent()) {
            if (!tech.get().isActive()) {
                throw new RuntimeException("Esta cuenta de técnico ha sido desactivada.");
            }
            if (passwordEncoder.matches(request.getPassword(), tech.get().getPasswordHash())) {
                return generateToken(tech.get().getId(), tech.get().getEmail(), tech.get().getRole().toString());
            }
        }

        // ¿Es Comercio?
        Optional<Merchant> merch = merchantRepository.findByContactEmail(request.getEmail());
        if (merch.isPresent()) {
            if (merch.get().getStatus() != Merchant.MerchantStatus.ACTIVE) {
                throw new RuntimeException("Tu cuenta está pendiente de activación o bloqueada. Revisa tu email.");
            }
            if (passwordEncoder.matches(request.getPassword(), merch.get().getPasswordHash())) {
                return generateToken(merch.get().getId(), merch.get().getContactEmail(), "MERCHANT");
            }
        }

        throw new RuntimeException("Credenciales inválidas");
    }

    // GENERAR TOKEN
    private AuthResponse generateToken(Integer userId, String email, String role) {
        String token = Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(SECRET_KEY)
                .compact();

        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setRole(role);
        response.setUserId(userId);
        return response;
    }

    // SOLICITAR CAMBIO (Genera token y manda email)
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

    // EJECUTAR CAMBIO (Recibe token y nueva pass)
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("El token ha caducado");
        }

        String encodedPass = passwordEncoder.encode(newPassword);

        if (resetToken.getUserType() == PasswordResetToken.UserType.TECHNICIAN) {
            Technician tech = technicianRepository.findByEmail(resetToken.getEmail())
                    .orElseThrow(() -> new RuntimeException("Usuario técnico no encontrado"));
            tech.setPasswordHash(encodedPass);
            technicianRepository.save(tech);
        } else {
            Merchant merch = merchantRepository.findByContactEmail(resetToken.getEmail())
                    .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));
            merch.setPasswordHash(encodedPass);
            merchantRepository.save(merch);
        }

        // Borrar el token usado
        tokenRepository.delete(resetToken);
    }

    public void changePassword(String email, String oldPassword, String newPassword) {
        // Busco primero si es un Técnico
        Optional<Technician> techOpt = technicianRepository.findByEmail(email);
        if (techOpt.isPresent()) {
            Technician tech = techOpt.get();
            if (!passwordEncoder.matches(oldPassword, tech.getPasswordHash())) {
                throw new RuntimeException("La contraseña actual es incorrecta.");
            }
            tech.setPasswordHash(passwordEncoder.encode(newPassword));
            technicianRepository.save(tech);
            return;
        }

        // Si no, busco si es un Comercio
        Optional<Merchant> merchOpt = merchantRepository.findByContactEmail(email);
        if (merchOpt.isPresent()) {
            Merchant merchant = merchOpt.get();
            if (!passwordEncoder.matches(oldPassword, merchant.getPasswordHash())) {
                throw new RuntimeException("La contraseña actual es incorrecta.");
            }
            merchant.setPasswordHash(passwordEncoder.encode(newPassword));
            merchantRepository.save(merchant);
            return;
        }

        throw new RuntimeException("Usuario no encontrado.");
    }
}