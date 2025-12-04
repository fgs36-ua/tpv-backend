package com.tpv.backend.repository;

import com.tpv.backend.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// JpaRepository ya tiene métodos como .save(), .findAll(), .delete()... ¡Magia!
public interface MerchantRepository extends JpaRepository<Merchant, Integer> {

    // Método extra para buscar por email (útil para el Login)
    Optional<Merchant> findByContactEmail(String email);

    // Método para buscar por la API Key pública (útil para la Pasarela de Pago)
    Optional<Merchant> findByApiKeyPublic(String apiKeyPublic);
}