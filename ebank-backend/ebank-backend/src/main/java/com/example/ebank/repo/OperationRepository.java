package com.example.ebank.repo;

import com.example.ebank.domain.Operation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationRepository extends JpaRepository<Operation, Long> {
  Page<Operation> findByBankAccount_IdOrderByOccurredAtDesc(Long bankAccountId, Pageable pageable);
}
