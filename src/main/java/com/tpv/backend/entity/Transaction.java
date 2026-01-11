package com.tpv.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "merchant_id", nullable = false)
    @JsonIgnoreProperties({"id", "apiKeySecret", "passwordHash", "plan", "createdAt", "contactEmail", "phone", "status"})
    private Merchant merchant;

    @Column(nullable = false)
    private BigDecimal amount;

    @Builder.Default
    @Column(length = 3)
    private String currency = "EUR";

    @Column(name = "card_number")
    private String cardNumber;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private TransactionStatus status = TransactionStatus.PENDING;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(unique = true)
    private String token;

    @Column(name = "callback_url")
    private String callbackUrl;

    @Column(name = "external_reference")
    private String externalReference;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum TransactionStatus {
        PENDING, COMPLETED, FAILED, REFUNDED, PARTIALLY_REFUNDED
    }
}