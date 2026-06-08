package com.flashcash.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Table séparée pour les données SENSIBLES financières.
 * Séparée de User intentionnellement pour la sécurité.
 *
 * Table: bank_accounts
 * Contient: solde, IBAN, infos bancaires
 *
 * Table: users
 * Contient: nom, prénom, email, mot de passe
 */
@Entity
@Table(name = "bank_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relation 1-to-1 avec User — chaque user a exactement un compte
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // IBAN saisi par l'utilisateur pour dépôt/retrait
    @Column(nullable = false, unique = true, length = 34)
    private String iban;

    // Solde du compte — séparé de User
    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column
    private LocalDateTime updatedAt;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Formate l'IBAN pour l'affichage : FR76 3000 1007 ...
    public String getFormattedIban() {
        if (iban == null) return null;
        return iban.replaceAll("(.{4})", "$1 ").trim();
    }

    // Masque l'IBAN pour la sécurité : FR76 **** **** **** 1234
    public String getMaskedIban() {
        if (iban == null || iban.length() < 8) return "****";
        return iban.substring(0, 4) + " **** **** **** " + iban.substring(iban.length() - 4);
    }
}
