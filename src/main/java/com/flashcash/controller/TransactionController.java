package com.flashcash.controller;

import com.flashcash.dto.TransactionRequest;
import com.flashcash.dto.TransactionResponse;
import com.flashcash.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * POST /api/transactions/deposit
     * Déposer de l'argent sur son compte
     * Body: { "amount": 100.00, "description": "Dépôt initial" }
     */
    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request
    ) {
        TransactionResponse response = transactionService.deposit(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/transactions/transfer
     * Envoyer de l'argent à un ami (connexion)
     * Body: { "receiverEmail": "bob@example.com", "amount": 50.00, "description": "Remboursement resto" }
     */
    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request
    ) {
        TransactionResponse response = transactionService.transfer(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/transactions/withdraw
     * Retirer de l'argent vers son compte bancaire
     * Body: { "amount": 75.00, "description": "Retrait mensuel" }
     */
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request
    ) {
        TransactionResponse response = transactionService.withdraw(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/transactions/history
     * Historique complet des transactions de l'utilisateur connecté
     */
    @GetMapping("/history")
    public ResponseEntity<List<TransactionResponse>> getHistory(Authentication authentication) {
        return ResponseEntity.ok(transactionService.getHistory(authentication.getName()));
    }
}
