package com.flashcash.dto;

import com.flashcash.model.BankAccount;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BankAccountResponse {
    private Long id;
    private String maskedIban;      // FR76 **** **** **** 1234
    private String formattedIban;   // FR76 3000 1007 ...  (visible dans profil)
    private BigDecimal balance;
    private LocalDateTime createdAt;

    public static BankAccountResponse from(BankAccount account) {
        BankAccountResponse dto = new BankAccountResponse();
        dto.setId(account.getId());
        dto.setMaskedIban(account.getMaskedIban());
        dto.setFormattedIban(account.getFormattedIban());
        dto.setBalance(account.getBalance());
        dto.setCreatedAt(account.getCreatedAt());
        return dto;
    }
}
