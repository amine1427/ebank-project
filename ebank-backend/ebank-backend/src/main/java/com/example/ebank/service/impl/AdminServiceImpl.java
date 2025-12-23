package com.example.ebank.service.impl;

import com.example.ebank.domain.*;
import com.example.ebank.dto.CreateAccountRequest;
import com.example.ebank.dto.CreateClientRequest;
import com.example.ebank.dto.CreateClientResponse;
import com.example.ebank.exception.BusinessException;
import com.example.ebank.exception.NotFoundException;
import com.example.ebank.repo.*;
import com.example.ebank.service.AdminService;
import com.example.ebank.service.MailService;
import com.example.ebank.util.RibValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
public class AdminServiceImpl implements AdminService {

  private final ClientRepository clients;
  private final AppUserRepository users;
  private final BankAccountRepository accounts;
  private final PasswordEncoder encoder;
  private final MailService mailService;

  public AdminServiceImpl(ClientRepository clients, AppUserRepository users, BankAccountRepository accounts,
                          PasswordEncoder encoder, MailService mailService) {
    this.clients = clients;
    this.users = users;
    this.accounts = accounts;
    this.encoder = encoder;
    this.mailService = mailService;
  }

  @Override
  @Transactional
  public CreateClientResponse createClient(CreateClientRequest req) {
    // RG_4 identity unique
    if (clients.existsByIdentityNumber(req.getIdentityNumber())) {
      throw new BusinessException("Le numéro d’identité doit être unique");
    }
    // RG_6 email unique
    if (clients.existsByEmail(req.getEmail())) {
      throw new BusinessException("L’adresse mail doit être unique");
    }

    Client c = Client.builder()
        .firstName(req.getFirstName())
        .lastName(req.getLastName())
        .identityNumber(req.getIdentityNumber())
        .birthDate(req.getBirthDate())
        .email(req.getEmail())
        .postalAddress(req.getPostalAddress())
        .build();
    clients.save(c);

    String login = buildLogin(c);
    if (users.existsByLogin(login)) {
      login = login + "." + c.getIdentityNumber();
    }
    String tempPassword = generateTempPassword();

    AppUser u = AppUser.builder()
        .login(login)
        .email(c.getEmail())
        .passwordHash(encoder.encode(tempPassword)) // RG_1 encrypted
        .role(Role.CLIENT)
        .client(c)
        .build();
    users.save(u);

    // RG_7 send mail (dev: logs)
    mailService.sendCredentials(c.getEmail(), login, tempPassword);

    return CreateClientResponse.builder()
        .clientId(c.getId())
        .login(login)
        .temporaryPassword(tempPassword)
        .build();
  }

  @Override
  @Transactional
  public void createAccount(CreateAccountRequest req) {
    // RG_8 identity must exist
    Client c = clients.findByIdentityNumber(req.getClientIdentityNumber())
        .orElseThrow(() -> new NotFoundException("Client introuvable pour ce numéro d’identité"));

    // RG_9 valid RIB
    if (!RibValidator.isValid(req.getRib())) {
      throw new BusinessException("Le RIB doit être un RIB valide");
    }

    if (accounts.findByRib(req.getRib()).isPresent()) {
      throw new BusinessException("Ce RIB existe déjà");
    }

    BankAccount acc = BankAccount.builder()
        .rib(req.getRib())
        .client(c)
        .status(AccountStatus.OUVERT) // RG_10
        .balance(BigDecimal.ZERO)
        .lastMovementAt(Instant.now())
        .build();
    accounts.save(acc);
    log.info("Account created for client {} with RIB {}", c.getIdentityNumber(), req.getRib());
  }

  private String buildLogin(Client c) {
    String ln = c.getLastName().trim().toLowerCase().replaceAll("[^a-z0-9]", "");
    String fn = c.getFirstName().trim().toLowerCase().replaceAll("[^a-z0-9]", "");
    String base = (fn.length() > 0 ? fn.substring(0,1) : "u") + ln;
    if (base.length() < 4) base = base + "client";
    return base;
  }

  private String generateTempPassword() {
    // simple random, demo-friendly
    return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
  }
}
