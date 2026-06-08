package com.flashcash.repository;

import com.flashcash.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Charge l'utilisateur ET son compte bancaire en une seule requête (évite le N+1)
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.bankAccount WHERE u.email = :email")
    Optional<User> findByEmailWithBankAccount(String email);
}
