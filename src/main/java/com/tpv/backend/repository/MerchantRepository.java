package com.tpv.backend.repository;

import com.tpv.backend.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MerchantRepository extends JpaRepository<Merchant, Integer> {
    Optional<Merchant> findByContactEmail(String email);
    Optional<Merchant> findByApiKeySecret(String apiKeySecret);

    long countByStatus(Merchant.MerchantStatus status);
    
    // Cuenta nuevos comercios registrados por día
    @Query("SELECT CAST(m.createdAt AS LocalDate) as fecha, COUNT(m) as total " +
           "FROM Merchant m " +
           "WHERE m.createdAt >= :startDate " +
           "GROUP BY CAST(m.createdAt AS LocalDate) " +
           "ORDER BY fecha ASC")
    List<Object[]> countDailyRegistrations(@Param("startDate") LocalDateTime startDate);
}