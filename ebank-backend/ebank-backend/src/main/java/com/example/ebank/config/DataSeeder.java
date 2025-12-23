package com.example.ebank.config;

import com.example.ebank.domain.*;
import com.example.ebank.repo.*;
import com.example.ebank.service.MailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Slf4j
@Configuration
public class DataSeeder {

  @Bean
  CommandLineRunner seed(AppUserRepository users, ClientRepository clients, BankAccountRepository accounts, OperationRepository ops,
                         PasswordEncoder encoder, MailService mail) {
    return args -> {
      if (users.count() > 0) return;

      // AGENT_GUICHET
      AppUser agent = AppUser.builder()
          .login("agent")
          .email("agent@ebank.local")
          .passwordHash(encoder.encode("agent123"))
          .role(Role.AGENT_GUICHET)
          .build();
      users.save(agent);

      // One CLIENT
      Client c = Client.builder()
          .firstName("Ali")
          .lastName("Client")
          .identityNumber("CIN123456")
          .birthDate(LocalDate.of(2000, 1, 1))
          .email("client@ebank.local")
          .postalAddress("1 rue de la Banque, Paris")
          .build();
      clients.save(c);

      AppUser cu = AppUser.builder()
          .login("client")
          .email(c.getEmail())
          .passwordHash(encoder.encode("client123"))
          .role(Role.CLIENT)
          .client(c)
          .build();
      users.save(cu);

      BankAccount a1 = BankAccount.builder()
          .rib("FR7630006000011234567890189")
          .client(c)
          .status(AccountStatus.OUVERT)
          .balance(new BigDecimal("1500.00"))
          .lastMovementAt(Instant.now())
          .build();
      accounts.save(a1);

      // Some operations
      Instant now = Instant.now();
      ops.save(Operation.builder().bankAccount(a1).type(OperationType.CREDIT).amount(new BigDecimal("1500.00"))
          .label("Dépôt initial").occurredAt(now.minusSeconds(86400)).build());
      ops.save(Operation.builder().bankAccount(a1).type(OperationType.DEBIT).amount(new BigDecimal("100.00"))
          .label("Paiement CB - Supermarché").occurredAt(now.minusSeconds(36000)).build());
      ops.save(Operation.builder().bankAccount(a1).type(OperationType.DEBIT).amount(new BigDecimal("50.00"))
          .label("Retrait DAB").occurredAt(now.minusSeconds(20000)).build());

      log.info("Seed done. Users: agent/agent123 (AGENT_GUICHET), client/client123 (CLIENT)");
      mail.sendCredentials(c.getEmail(), cu.getLogin(), "client123");
    };
  }
}
