package com.tpv.backend.controller;

import com.tpv.backend.entity.Merchant;
import com.tpv.backend.repository.MerchantRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/merchants")
@Tag(name = "Gestión de Comercios", description = "Operaciones del propio comercio")
public class MerchantController {

    @Autowired
    private MerchantRepository merchantRepository;

    @GetMapping("/me")
    @Operation(summary = "Mi Perfil", description = "Devuelve los datos del comercio logueado (incluidas las API Keys).")
    public ResponseEntity<Merchant> getMyProfile() {
        // 1. Sacamos el email del token
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        // 2. Buscamos el comercio en la BD
        Merchant merchant = merchantRepository.findByContactEmail(email)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        return ResponseEntity.ok(merchant);
    }
}