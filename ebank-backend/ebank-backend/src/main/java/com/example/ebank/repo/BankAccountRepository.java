package com.example.ebank.repo;

import com.example.ebank.domain.BankAccount;
import com.example.ebank.domain.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
  Optional<BankAccount> findByRib(String rib);
  List<BankAccount> findByClientOrderByLastMovementAtDesc(Client client);
}
