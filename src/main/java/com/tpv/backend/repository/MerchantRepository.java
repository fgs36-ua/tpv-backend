package com.tpv.backend.repository;

import com.tpv.backend.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MerchantRepository extends JpaRepository<Merchant, Integer> {
    Optional<Merchant> findByContactEmail(String email);
    Optional<Merchant> findByApiKeySecret(String apiKeySecret);

    long countByStatus(Merchant.MerchantStatus status);
}