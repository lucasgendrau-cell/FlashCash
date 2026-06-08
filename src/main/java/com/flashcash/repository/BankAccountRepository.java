package com.flashcash.repository;

import com.flashcash.model.BankAccount;
import com.flashcash.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    Optional<BankAccount> findByUser(User user);

    Optional<BankAccount> findByIban(String iban);

    boolean existsByIban(String iban);
}
