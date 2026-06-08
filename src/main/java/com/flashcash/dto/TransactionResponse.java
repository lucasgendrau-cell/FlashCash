package com.flashcash.dto;

import com.flashcash.model.Transaction;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponse {
    private Long id;
    private String senderEmail;
    private String senderName;
    private String receiverEmail;
    private String receiverName;
    private BigDecimal amount;
    private BigDecimal fee;
    private BigDecimal netAmount;
    private String type;
    private String description;
    private LocalDateTime createdAt;

    public static TransactionResponse from(Transaction t) {
        TransactionResponse dto = new TransactionResponse();
        dto.setId(t.getId());
        dto.setAmount(t.getAmount());
        dto.setFee(t.getFee());
        dto.setNetAmount(t.getNetAmount());
        dto.setType(t.getType().name());
        dto.setDescription(t.getDescription());
        dto.setCreatedAt(t.getCreatedAt());

        if (t.getSender() != null) {
            dto.setSenderEmail(t.getSender().getEmail());
            dto.setSenderName(t.getSender().getFullName());
        }
        if (t.getReceiver() != null) {
            dto.setReceiverEmail(t.getReceiver().getEmail());
            dto.setReceiverName(t.getReceiver().getFullName());
        }
        return dto;
    }
}
