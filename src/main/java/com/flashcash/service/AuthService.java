package com.flashcash.service;

import com.flashcash.config.JwtUtils;
import com.flashcash.dto.AuthResponse;
import com.flashcash.dto.LoginRequest;
import com.flashcash.dto.RegisterRequest;
import com.flashcash.exception.BadRequestException;
import com.flashcash.model.BankAccount;
import com.flashcash.model.User;
import com.flashcash.repository.BankAccountRepository;
import com.flashcash.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BankAccountRepository bankAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Vérification email unique
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Un compte existe déjà avec cet email : " + request.getEmail());
        }

        // Vérification IBAN unique
        String cleanIban = request.getIban().replaceAll("\\s", "").toUpperCase();
        if (bankAccountRepository.existsByIban(cleanIban)) {
            throw new BadRequestException("Cet IBAN est déjà associé à un compte.");
        }

        // 1. Créer l'utilisateur (table users — données identité)
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();
        user = userRepository.save(user);

        // 2. Créer le compte bancaire (table bank_accounts — données sensibles)
        BankAccount account = BankAccount.builder()
                .user(user)
                .iban(cleanIban)
                .build();
        bankAccountRepository.save(account);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtils.generateToken(userDetails);

        return new AuthResponse(token, user.getEmail(), user.getFullName());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtils.generateToken(userDetails);
        return new AuthResponse(token, user.getEmail(), user.getFullName());
    }
}
