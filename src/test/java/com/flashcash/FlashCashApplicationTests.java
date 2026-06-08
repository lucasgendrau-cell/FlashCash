package com.flashcash;

import com.flashcash.dto.LoginRequest;
import com.flashcash.dto.RegisterRequest;
import com.flashcash.dto.TransactionRequest;
import com.flashcash.model.User;
import com.flashcash.repository.UserRepository;
import com.flashcash.service.AuthService;
import com.flashcash.service.TransactionService;
import com.flashcash.service.UserService;
import com.flashcash.dto.AddFriendRequest;
import com.flashcash.exception.BadRequestException;
import com.flashcash.exception.InsufficientFundsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class FlashCashApplicationTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        // Inscription de deux utilisateurs de test
        RegisterRequest aliceReq = new RegisterRequest();
        aliceReq.setFirstName("Alice");
        aliceReq.setLastName("Test");
        aliceReq.setEmail("alice@test.com");
        aliceReq.setPassword("password123");
        authService.register(aliceReq);

        RegisterRequest bobReq = new RegisterRequest();
        bobReq.setFirstName("Bob");
        bobReq.setLastName("Test");
        bobReq.setEmail("bob@test.com");
        bobReq.setPassword("password123");
        authService.register(bobReq);
    }

    @Test
    void testRegisterAndLogin() {
        var loginReq = new LoginRequest();
        loginReq.setEmail("alice@test.com");
        loginReq.setPassword("password123");

        var response = authService.login(loginReq);

        assertNotNull(response.getToken());
        assertEquals("alice@test.com", response.getEmail());
    }

    @Test
    void testRegisterDuplicateEmail() {
        RegisterRequest duplicate = new RegisterRequest();
        duplicate.setFirstName("Alice2");
        duplicate.setLastName("Test2");
        duplicate.setEmail("alice@test.com"); // email déjà pris
        duplicate.setPassword("password123");

        assertThrows(BadRequestException.class, () -> authService.register(duplicate));
    }

    @Test
    void testDeposit() {
        var req = new TransactionRequest();
        req.setAmount(new BigDecimal("100.00"));
        req.setDescription("Test dépôt");

        var result = transactionService.deposit("alice@test.com", req);

        assertEquals(new BigDecimal("100.00"), result.getAmount());
        assertEquals(BigDecimal.ZERO, result.getFee());

        User alice = userRepository.findByEmail("alice@test.com").orElseThrow();
        assertEquals(new BigDecimal("100.00"), alice.getBalance());
    }

    @Test
    void testTransferSuccess() {
        // Alice dépose 200€
        var deposit = new TransactionRequest();
        deposit.setAmount(new BigDecimal("200.00"));
        transactionService.deposit("alice@test.com", deposit);

        // Alice ajoute Bob comme ami
        var addFriend = new AddFriendRequest();
        addFriend.setEmail("bob@test.com");
        userService.addFriend("alice@test.com", addFriend);

        // Alice envoie 100€ à Bob
        var transfer = new TransactionRequest();
        transfer.setReceiverEmail("bob@test.com");
        transfer.setAmount(new BigDecimal("100.00"));

        var result = transactionService.transfer("alice@test.com", transfer);

        // Frais = 100 * 0.005 = 0.50€
        assertEquals(new BigDecimal("0.50"), result.getFee());
        // Alice débité de 100 + 0.50 = 100.50€ → solde = 200 - 100.50 = 99.50€
        User alice = userRepository.findByEmail("alice@test.com").orElseThrow();
        assertEquals(new BigDecimal("99.50"), alice.getBalance());
        // Bob reçoit 100 - 0.50 = 99.50€
        User bob = userRepository.findByEmail("bob@test.com").orElseThrow();
        assertEquals(new BigDecimal("99.50"), bob.getBalance());
    }

    @Test
    void testTransferInsufficientFunds() {
        // Alice ajoute Bob
        var addFriend = new AddFriendRequest();
        addFriend.setEmail("bob@test.com");
        userService.addFriend("alice@test.com", addFriend);

        // Alice essaie d'envoyer 1000€ sans avoir de solde
        var transfer = new TransactionRequest();
        transfer.setReceiverEmail("bob@test.com");
        transfer.setAmount(new BigDecimal("1000.00"));

        assertThrows(InsufficientFundsException.class,
                () -> transactionService.transfer("alice@test.com", transfer));
    }

    @Test
    void testTransferToSelf() {
        var transfer = new TransactionRequest();
        transfer.setReceiverEmail("alice@test.com");
        transfer.setAmount(new BigDecimal("50.00"));

        assertThrows(BadRequestException.class,
                () -> transactionService.transfer("alice@test.com", transfer));
    }

    @Test
    void testAddFriendDuplicate() {
        var req = new AddFriendRequest();
        req.setEmail("bob@test.com");

        userService.addFriend("alice@test.com", req);

        assertThrows(BadRequestException.class,
                () -> userService.addFriend("alice@test.com", req));
    }

    @Test
    void testWithdraw() {
        // Dépôt d'abord
        var deposit = new TransactionRequest();
        deposit.setAmount(new BigDecimal("100.00"));
        transactionService.deposit("alice@test.com", deposit);

        // Retrait de 50€
        var withdraw = new TransactionRequest();
        withdraw.setAmount(new BigDecimal("50.00"));
        var result = transactionService.withdraw("alice@test.com", withdraw);

        // Frais = 50 * 0.005 = 0.25€ → total débité = 50.25 → solde restant = 49.75
        assertEquals(new BigDecimal("0.25"), result.getFee());
        User alice = userRepository.findByEmail("alice@test.com").orElseThrow();
        assertEquals(new BigDecimal("49.75"), alice.getBalance());
    }

    @Test
    void testTransactionHistory() {
        var deposit = new TransactionRequest();
        deposit.setAmount(new BigDecimal("100.00"));
        transactionService.deposit("alice@test.com", deposit);

        var history = transactionService.getHistory("alice@test.com");

        assertFalse(history.isEmpty());
        assertEquals(1, history.size());
        assertEquals("DEPOSIT", history.get(0).getType());
    }
}
