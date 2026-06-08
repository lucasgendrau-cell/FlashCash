package com.flashcash.dto;

import com.flashcash.model.User;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String fullName;
    private LocalDateTime createdAt;
    // Les données financières sont dans bankAccount (objet séparé)
    private BankAccountResponse bankAccount;

    public static UserResponse from(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setFullName(user.getFullName());
        dto.setCreatedAt(user.getCreatedAt());
        if (user.getBankAccount() != null) {
            dto.setBankAccount(BankAccountResponse.from(user.getBankAccount()));
        }
        return dto;
    }
}
