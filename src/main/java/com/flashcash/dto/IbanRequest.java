package com.flashcash.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class IbanRequest {

    @NotBlank(message = "L'IBAN est obligatoire")
    @Pattern(
        regexp = "^[A-Z]{2}[0-9]{2}[A-Z0-9]{4}[0-9]{7}([A-Z0-9]?){0,16}$",
        message = "Format IBAN invalide (ex: FR7630001007941234567890185)"
    )
    private String iban;
}
