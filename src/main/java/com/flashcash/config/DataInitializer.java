package com.flashcash.config;

import com.flashcash.model.BankAccount;
import com.flashcash.model.User;
import com.flashcash.repository.BankAccountRepository;
import com.flashcash.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    @Bean
    CommandLineRunner initData(UserRepository userRepository,
                               BankAccountRepository bankAccountRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {

                // Crée les users (table users — identité)
                User alice = userRepository.save(User.builder()
                        .firstName("Alice").lastName("Martin")
                        .email("alice@example.com")
                        .password(passwordEncoder.encode("password123"))
                        .build());

                User bob = userRepository.save(User.builder()
                        .firstName("Bob").lastName("Dupont")
                        .email("bob@example.com")
                        .password(passwordEncoder.encode("password123"))
                        .build());

                User charlie = userRepository.save(User.builder()
                        .firstName("Charlie").lastName("Leblanc")
                        .email("charlie@example.com")
                        .password(passwordEncoder.encode("password123"))
                        .build());

                // Crée les comptes bancaires (table bank_accounts — données sensibles)
                bankAccountRepository.save(BankAccount.builder()
                        .user(alice).iban("FR7630001007941234567890185")
                        .balance(new BigDecimal("500.00")).build());

                bankAccountRepository.save(BankAccount.builder()
                        .user(bob).iban("FR7614508059427892940555443")
                        .balance(new BigDecimal("200.00")).build());

                bankAccountRepository.save(BankAccount.builder()
                        .user(charlie).iban("FR7610278062276516716678344")
                        .balance(new BigDecimal("150.00")).build());

                // Alice et Bob sont amis
                alice.getConnections().add(bob);
                bob.getConnections().add(alice);
                userRepository.save(alice);
                userRepository.save(bob);

                log.info("══════════════════════════════════════════════════════");
                log.info("  ✅ Données de démo initialisées !");
                log.info("  📧 alice@example.com   / password123  (solde: 500€)");
                log.info("  📧 bob@example.com     / password123  (solde: 200€)");
                log.info("  📧 charlie@example.com / password123  (solde: 150€)");
                log.info("  🏦 Table users        → identité (nom, email, mdp)");
                log.info("  🔒 Table bank_accounts → solde + IBAN (séparés !)");
                log.info("══════════════════════════════════════════════════════");
            }
        };
    }
}
