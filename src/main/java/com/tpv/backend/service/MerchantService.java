package com.tpv.backend.service;

import com.tpv.backend.dto.MerchantUpdateRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Plan;
import com.tpv.backend.repository.MerchantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MerchantService {

    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private EmailService emailService;

    @Value("${frontend.url}")
    private String frontendUrl;

    public Merchant getMerchantByEmail(String email) {
        return merchantRepository.findByContactEmail(email)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));
    }

    public Merchant regenerateKeys(String email) {
        Merchant merchant = getMerchantByEmail(email);
        merchant.setApiKeySecret("sk_" + UUID.randomUUID().toString());
        return merchantRepository.save(merchant);
    }

    public Merchant updateMyProfile(String emailLogueado, MerchantUpdateRequest request) {
        Merchant merchant = getMerchantByEmail(emailLogueado);

        // Si cambia email verificar que no esté ocupado
        if (!merchant.getContactEmail().equals(request.getContactEmail()) &&
                merchantRepository.findByContactEmail(request.getContactEmail()).isPresent()) {
            throw new RuntimeException("Ese email ya está registrado por otro usuario.");
        }

        merchant.setFiscalName(request.getFiscalName());
        merchant.setContactEmail(request.getContactEmail());
        merchant.setPhone(request.getPhone());

        return merchantRepository.save(merchant);
    }

    public Plan getMerchantPlan(String email) {
        return getMerchantByEmail(email).getPlan();
    }

    public Page<Merchant> getAllMerchants(Pageable pageable) {
        return merchantRepository.findAll(pageable);
    }

    public Merchant updateMerchantStatus(Integer id, String statusStr) {
        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        try {
            Merchant.MerchantStatus newStatus = Merchant.MerchantStatus.valueOf(statusStr.toUpperCase());
            merchant.setStatus(newStatus);

            // Enviar emails
            if (newStatus == Merchant.MerchantStatus.ACTIVE) {
                String asunto = "¡Bienvenido a TPV! Tu cuenta ha sido activada";
                String cuerpo = "Hola " + merchant.getFiscalName() + ",\n\n" +
                        "El administrador ha validado tu documentación.\n" +
                        "Ya puedes iniciar sesión en la plataforma para obtener tus API Keys y empezar a cobrar.\n\n" +
                        "Accede aquí: " + frontendUrl + "/login";

                emailService.sendEmail(merchant.getContactEmail(), asunto, cuerpo);

            } else if (newStatus == Merchant.MerchantStatus.BLOCKED) {
                String asunto = "AVISO: Cuenta Suspendida";
                String cuerpo = "Hola,\n\n" +
                        "Tu cuenta de comercio ha sido bloqueada por incumplir los términos de servicio.\n" +
                        "Si crees que es un error, contacta con soporte.";

                emailService.sendEmail(merchant.getContactEmail(), asunto, cuerpo);
            }

        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado inválido. Usa: PENDING, ACTIVE, BLOCKED");
        }

        return merchantRepository.save(merchant);
    }

    public Merchant updateMerchantByAdmin(Integer id, Merchant datosNuevos) {
        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        if (!merchant.getContactEmail().equals(datosNuevos.getContactEmail()) &&
                merchantRepository.findByContactEmail(datosNuevos.getContactEmail()).isPresent()) {
            throw new RuntimeException("El email '" + datosNuevos.getContactEmail() + "' ya está en uso por otro comercio.");
        }

        merchant.setFiscalName(datosNuevos.getFiscalName());
        merchant.setContactEmail(datosNuevos.getContactEmail());
        merchant.setPhone(datosNuevos.getPhone());

        return merchantRepository.save(merchant);
    }

    public long countMerchants() {
        return merchantRepository.count();
    }

    public long countPendingMerchants() {
        return merchantRepository.countByStatus(Merchant.MerchantStatus.PENDING);
    }
}