package com.example.ebank.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bank_accounts",
    uniqueConstraints = { @UniqueConstraint(name = "uk_account_rib", columnNames = "rib") })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BankAccount {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 40)
  private String rib;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private Client client;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private AccountStatus status;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal balance;

  @Column(nullable = false)
  private Instant lastMovementAt;
}
