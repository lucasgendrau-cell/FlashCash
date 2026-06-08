package com.flashcash.service;

import com.flashcash.dto.AddFriendRequest;
import com.flashcash.dto.BankAccountResponse;
import com.flashcash.dto.IbanRequest;
import com.flashcash.dto.UserResponse;
import com.flashcash.exception.BadRequestException;
import com.flashcash.exception.ResourceNotFoundException;
import com.flashcash.model.BankAccount;
import com.flashcash.model.User;
import com.flashcash.repository.BankAccountRepository;
import com.flashcash.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BankAccountRepository bankAccountRepository;

    public User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + email));
    }

    public BankAccount getBankAccount(User user) {
        return bankAccountRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Compte bancaire introuvable pour : " + user.getEmail()));
    }

    public UserResponse getProfile(String email) {
        User user = userRepository.findByEmailWithBankAccount(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + email));
        return UserResponse.from(user);
    }

    @Transactional
    public BankAccountResponse updateIban(String email, IbanRequest request) {
        User user = getCurrentUser(email);
        BankAccount account = getBankAccount(user);

        String cleanIban = request.getIban().replaceAll("\\s", "").toUpperCase();

        // Vérifie que l'IBAN n'est pas déjà pris par quelqu'un d'autre
        bankAccountRepository.findByIban(cleanIban).ifPresent(existing -> {
            if (!existing.getUser().getId().equals(user.getId())) {
                throw new BadRequestException("Cet IBAN est déjà associé à un autre compte.");
            }
        });

        account.setIban(cleanIban);
        return BankAccountResponse.from(bankAccountRepository.save(account));
    }

    @Transactional
    public UserResponse addFriend(String currentUserEmail, AddFriendRequest request) {
        User currentUser = getCurrentUser(currentUserEmail);

        if (currentUserEmail.equalsIgnoreCase(request.getEmail())) {
            throw new BadRequestException("Vous ne pouvez pas vous ajouter vous-même.");
        }

        User friend = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun utilisateur trouvé avec l'email : " + request.getEmail()));

        boolean alreadyFriend = currentUser.getConnections().stream()
                .anyMatch(u -> u.getEmail().equals(friend.getEmail()));
        if (alreadyFriend) {
            throw new BadRequestException("Cet utilisateur est déjà dans vos connexions.");
        }

        currentUser.getConnections().add(friend);
        userRepository.save(currentUser);
        return UserResponse.from(currentUser);
    }

    public List<UserResponse> getFriends(String email) {
        User user = getCurrentUser(email);
        return user.getConnections().stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
    }
}
