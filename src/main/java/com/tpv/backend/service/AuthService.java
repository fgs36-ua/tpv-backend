package com.tpv.backend.service;

import com.tpv.backend.dto.AuthResponse;
import com.tpv.backend.dto.LoginRequest;
import com.tpv.backend.dto.MerchantRegisterRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.PasswordResetToken;
import com.tpv.backend.entity.Plan;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.PasswordResetTokenRepository;
import com.tpv.backend.repository.PlanRepository;
import com.tpv.backend.repository.TechnicianRepository;
import com.tpv.backend.utils.AppConstants;
import com.tpv.backend.utils.EmailComposer;
import com.tpv.backend.utils.EmailMessage;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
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
    @Autowired
    private EmailComposer emailComposer;
    @Autowired
    @Qualifier("jwtSecretKey")
    private SecretKey secretKey;

    @Value("${frontend.url}")
    private String frontendUrl;

    // REGISTRO DE COMERCIO
    public Merchant registerMerchant(MerchantRegisterRequest request) {
        Plan defaultPlan = planRepository.findByName(Plan.PlanType.PREMIUM)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.PLAN_NOT_FOUND));

        Merchant merchant = Merchant.builder()
                .fiscalName(request.getFiscalName())
                .contactEmail(request.getContactEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .apiKeySecret(AppConstants.Security.API_KEY_PREFIX + UUID.randomUUID().toString())
                .status(Merchant.MerchantStatus.PENDING)
                .plan(defaultPlan)
                .build();

        Merchant savedMerchant = merchantRepository.save(merchant);

        try {
            List<Technician> admins = technicianRepository.findByRole(Technician.TechnicianRole.ADMIN);

            for (Technician admin : admins) {
                EmailMessage msg = emailComposer.buildNewMerchantNotice(admin.getFullName(), savedMerchant);
                emailService.sendEmail(admin.getEmail(), msg.getSubject(), msg.getBody());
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
            if (!tech.get().getActive()) {
                throw new RuntimeException(AppConstants.ErrorMessages.ACCOUNT_DISABLED);
            }
            if (passwordEncoder.matches(request.getPassword(), tech.get().getPasswordHash())) {
                return generateToken(tech.get().getId(), tech.get().getEmail(), tech.get().getRole().toString());
            }
        }

        // ¿Es Comercio?
        Optional<Merchant> merch = merchantRepository.findByContactEmail(request.getEmail());
        if (merch.isPresent()) {
            if (merch.get().getStatus() != Merchant.MerchantStatus.ACTIVE) {
                throw new RuntimeException(AppConstants.ErrorMessages.ACCOUNT_NOT_ACTIVE);
            }
            if (passwordEncoder.matches(request.getPassword(), merch.get().getPasswordHash())) {
                return generateToken(merch.get().getId(), merch.get().getContactEmail(), AppConstants.Security.ROLE_MERCHANT);
            }
        }

        throw new RuntimeException(AppConstants.ErrorMessages.CREDENTIALS_INVALID);
    }

    // GENERAR TOKEN
    private AuthResponse generateToken(Integer userId, String email, String role) {
        String token = Jwts.builder()
                .subject(email)
                .claim(AppConstants.Security.CLAIM_USER_ID, userId)
                .claim(AppConstants.Security.CLAIM_ROLE, role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + AppConstants.Security.JWT_EXPIRATION_MS))
                .signWith(secretKey)
                .compact();

        return AuthResponse.builder()
                .token(token)
                .role(role)
                .userId(userId)
                .build();
    }

    // SOLICITAR CAMBIO
    public void forgotPassword(String email) {
        // Buscamos si existe en Técnicos o Comercios
        Optional<Technician> tech = technicianRepository.findByEmail(email);
        Optional<Merchant> merch = merchantRepository.findByContactEmail(email);

        if (tech.isEmpty() && merch.isEmpty()) {
            return; // Por seguridad, no decimos si el email existe o no
        }

        // Crear Token
        String tokenStr = UUID.randomUUID().toString();
        PasswordResetToken.UserType userType = tech.isPresent() ? PasswordResetToken.UserType.TECHNICIAN : PasswordResetToken.UserType.MERCHANT;

        PasswordResetToken tokenEntity = PasswordResetToken.builder()
                .token(tokenStr)
                .email(email)
                .expiryDate(LocalDateTime.now().plusHours(1)) // Caduca en 1 hora
                .userType(userType)
                .build();

        tokenRepository.save(tokenEntity);

        // Enviar Email
        String link = frontendUrl + AppConstants.Business.PATH_RESET_PASSWORD + tokenStr;
        EmailMessage msg = emailComposer.buildPasswordRecovery(link);
        emailService.sendEmail(email, msg.getSubject(), msg.getBody());
    }

    // EJECUTAR CAMBIO
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TOKEN_INVALID));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException(AppConstants.ErrorMessages.TOKEN_EXPIRED);
        }

        String encodedPass = passwordEncoder.encode(newPassword);

        if (resetToken.getUserType() == PasswordResetToken.UserType.TECHNICIAN) {
            Technician tech = technicianRepository.findByEmail(resetToken.getEmail())
                    .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.USER_NOT_FOUND));
            tech.setPasswordHash(encodedPass);
            technicianRepository.save(tech);
        } else {
            Merchant merch = merchantRepository.findByContactEmail(resetToken.getEmail())
                    .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.MERCHANT_NOT_FOUND));
            merch.setPasswordHash(encodedPass);
            merchantRepository.save(merch);
        }

        // Borrar el token usado
        tokenRepository.delete(resetToken);
    }

    // CAMBIAR CONTRASEÑA
    public void changePassword(String email, String oldPassword, String newPassword) {
        // Busco primero si es un Técnico
        Optional<Technician> techOpt = technicianRepository.findByEmail(email);
        if (techOpt.isPresent()) {
            Technician tech = techOpt.get();
            if (!passwordEncoder.matches(oldPassword, tech.getPasswordHash())) {
                throw new RuntimeException(AppConstants.ErrorMessages.PASS_INCORRECT);
            }
            tech.setPasswordHash(passwordEncoder.encode(newPassword));
            technicianRepository.save(tech);
            return;
        }

        // Si no, es Comercio
        Merchant merch = merchantRepository.findByContactEmail(email)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.USER_NOT_FOUND));

        if (!passwordEncoder.matches(oldPassword, merch.getPasswordHash())) {
            throw new RuntimeException(AppConstants.ErrorMessages.PASS_INCORRECT);
        }
        merch.setPasswordHash(passwordEncoder.encode(newPassword));
        merchantRepository.save(merch);
    }
}
