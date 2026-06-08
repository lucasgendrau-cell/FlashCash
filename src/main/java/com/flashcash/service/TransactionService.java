package com.flashcash.service;

import com.flashcash.dto.TransactionRequest;
import com.flashcash.dto.TransactionResponse;
import com.flashcash.exception.BadRequestException;
import com.flashcash.exception.InsufficientFundsException;
import com.flashcash.exception.ResourceNotFoundException;
import com.flashcash.model.BankAccount;
import com.flashcash.model.Transaction;
import com.flashcash.model.Transaction.TransactionType;
import com.flashcash.model.User;
import com.flashcash.repository.BankAccountRepository;
import com.flashcash.repository.TransactionRepository;
import com.flashcash.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final BankAccountRepository bankAccountRepository;
    private final UserService userService;

    @Value("${app.transaction.fee}")
    private BigDecimal feeRate;

    /**
     * Dépôt depuis l'IBAN de l'utilisateur vers son compte Flash Cash.
     * Pas de frais sur les dépôts.
     */
    @Transactional
    public TransactionResponse deposit(String currentUserEmail, TransactionRequest request) {
        User user = userService.getCurrentUser(currentUserEmail);
        BankAccount account = userService.getBankAccount(user);

        // Vérifie que l'utilisateur a bien un IBAN configuré
        if (account.getIban() == null || account.getIban().isBlank()) {
            throw new BadRequestException("Vous devez configurer un IBAN avant de déposer de l'argent.");
        }

        account.setBalance(account.getBalance().add(request.getAmount()));
        bankAccountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .receiver(user)
                .amount(request.getAmount())
                .fee(BigDecimal.ZERO)
                .netAmount(request.getAmount())
                .type(TransactionType.DEPOSIT)
                .description(request.getDescription() != null ? request.getDescription() : "Dépôt depuis " + account.getMaskedIban())
                .build();

        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    /**
     * Virement Flash Cash vers un ami connecté.
     * Frais de 0.5%.
     */
    @Transactional
    public TransactionResponse transfer(String currentUserEmail, TransactionRequest request) {
        if (request.getReceiverEmail() == null || request.getReceiverEmail().isBlank()) {
            throw new BadRequestException("L'email du destinataire est obligatoire.");
        }
        if (currentUserEmail.equalsIgnoreCase(request.getReceiverEmail())) {
            throw new BadRequestException("Vous ne pouvez pas vous envoyer de l'argent à vous-même.");
        }

        User sender = userService.getCurrentUser(currentUserEmail);
        BankAccount senderAccount = userService.getBankAccount(sender);

        User receiver = userRepository.findByEmail(request.getReceiverEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Destinataire introuvable : " + request.getReceiverEmail()));
        BankAccount receiverAccount = userService.getBankAccount(receiver);

        // Vérification connexion
        boolean isConnection = sender.getConnections().stream()
                .anyMatch(u -> u.getEmail().equals(receiver.getEmail()));
        if (!isConnection) {
            throw new BadRequestException("Vous ne pouvez envoyer de l'argent qu'à vos connexions.");
        }

        BigDecimal fee        = request.getAmount().multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalDebit = request.getAmount().add(fee);
        BigDecimal netAmount  = request.getAmount().subtract(fee);

        if (senderAccount.getBalance().compareTo(totalDebit) < 0) {
            throw new InsufficientFundsException(
                String.format("Solde insuffisant. Disponible : %.2f€, Nécessaire : %.2f€",
                        senderAccount.getBalance(), totalDebit));
        }

        // Atomique — @Transactional garantit que les deux saves réussissent ou les deux échouent
        senderAccount.setBalance(senderAccount.getBalance().subtract(totalDebit));
        receiverAccount.setBalance(receiverAccount.getBalance().add(netAmount));
        bankAccountRepository.save(senderAccount);
        bankAccountRepository.save(receiverAccount);

        Transaction transaction = Transaction.builder()
                .sender(sender)
                .receiver(receiver)
                .amount(request.getAmount())
                .fee(fee)
                .netAmount(netAmount)
                .type(TransactionType.TRANSFER)
                .description(request.getDescription() != null ? request.getDescription() : "Virement")
                .build();

        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    /**
     * Retrait depuis Flash Cash vers l'IBAN de l'utilisateur.
     * Frais de 0.5%.
     */
    @Transactional
    public TransactionResponse withdraw(String currentUserEmail, TransactionRequest request) {
        User user = userService.getCurrentUser(currentUserEmail);
        BankAccount account = userService.getBankAccount(user);

        if (account.getIban() == null || account.getIban().isBlank()) {
            throw new BadRequestException("Vous devez configurer un IBAN avant de retirer de l'argent.");
        }

        BigDecimal fee        = request.getAmount().multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalDebit = request.getAmount().add(fee);
        BigDecimal netAmount  = request.getAmount().subtract(fee);

        if (account.getBalance().compareTo(totalDebit) < 0) {
            throw new InsufficientFundsException(
                String.format("Solde insuffisant. Disponible : %.2f€, Nécessaire : %.2f€",
                        account.getBalance(), totalDebit));
        }

        account.setBalance(account.getBalance().subtract(totalDebit));
        bankAccountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .sender(user)
                .amount(request.getAmount())
                .fee(fee)
                .netAmount(netAmount)
                .type(TransactionType.WITHDRAWAL)
                .description(request.getDescription() != null ? request.getDescription() :
                        "Retrait vers " + account.getMaskedIban())
                .build();

        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    public List<TransactionResponse> getHistory(String currentUserEmail) {
        User user = userService.getCurrentUser(currentUserEmail);
        return transactionRepository.findAllByUser(user)
                .stream()
                .map(TransactionResponse::from)
                .collect(Collectors.toList());
    }
}
