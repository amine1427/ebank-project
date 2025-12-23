package com.example.ebank.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="operations", indexes = {
    @Index(name="idx_op_account_date", columnList = "bankAccount_id, occurredAt")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Operation {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private BankAccount bankAccount;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private OperationType type;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal amount;

  @Column(nullable = false, length = 255)
  private String label;

  @Column(nullable = false)
  private Instant occurredAt;
}
