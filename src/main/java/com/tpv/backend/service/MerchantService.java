package com.tpv.backend.service;

import com.tpv.backend.dto.MerchantUpdateRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Plan;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.utils.AppConstants;
import com.tpv.backend.utils.EmailComposer;
import com.tpv.backend.utils.EmailMessage;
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

    @Autowired
    private EmailComposer emailComposer;

    @Value("${frontend.url}")
    private String frontendUrl;

    public Merchant getMerchantByEmail(String email) {
        return merchantRepository.findByContactEmail(email)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));
    }

    public String regenerateKeys(String email) {
        Merchant merchant = getMerchantByEmail(email);
        String newApiKey = AppConstants.Security.API_KEY_PREFIX + UUID.randomUUID().toString();
        merchant.setApiKeySecret(newApiKey);
        merchantRepository.save(merchant);
        return newApiKey;
    }

    public Merchant updateMyProfile(String emailLogueado, MerchantUpdateRequest request) {
        Merchant merchant = getMerchantByEmail(emailLogueado);

        // Si cambia email verificar que no esté ocupado
        if (!merchant.getContactEmail().equals(request.getContactEmail()) &&
                merchantRepository.findByContactEmail(request.getContactEmail()).isPresent()) {
            throw new RuntimeException(AppConstants.ErrorMessages.EMAIL_ALREADY_EXISTS);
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

    public Page<Merchant> searchMerchants(String search, Pageable pageable) {
        return merchantRepository.searchByText(search, pageable);
    }

    public Merchant updateMerchantStatus(Integer id, String statusStr) {
        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        try {
            Merchant.MerchantStatus newStatus = Merchant.MerchantStatus.valueOf(statusStr.toUpperCase());
            merchant.setStatus(newStatus);

            // Enviar emails
            if (newStatus == Merchant.MerchantStatus.ACTIVE) {
                String loginUrl = frontendUrl + "/login";

                EmailMessage msg = emailComposer.buildAccountActivated(merchant.getFiscalName(), loginUrl);
                emailService.sendEmail(merchant.getContactEmail(), msg.getSubject(), msg.getBody());

            } else if (newStatus == Merchant.MerchantStatus.BLOCKED) {

                EmailMessage msg = emailComposer.buildAccountBlocked();
                emailService.sendEmail(merchant.getContactEmail(), msg.getSubject(), msg.getBody());
            }

        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado inválido. Usa: PENDING, ACTIVE, BLOCKED");
        }

        return merchantRepository.save(merchant);
    }

    public Merchant updateMerchantByAdmin(Integer id, MerchantUpdateRequest datosNuevos) {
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
