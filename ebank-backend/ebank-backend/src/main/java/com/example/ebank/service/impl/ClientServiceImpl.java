package com.example.ebank.service.impl;

import com.example.ebank.domain.*;
import com.example.ebank.dto.*;
import com.example.ebank.exception.BusinessException;
import com.example.ebank.exception.NotFoundException;
import com.example.ebank.repo.*;
import com.example.ebank.service.ClientService;
import com.example.ebank.util.RibValidator;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ClientServiceImpl implements ClientService {

  private final AppUserRepository users;
  private final BankAccountRepository accounts;
  private final OperationRepository operations;

  private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;

  public ClientServiceImpl(AppUserRepository users, BankAccountRepository accounts, OperationRepository operations) {
    this.users = users;
    this.accounts = accounts;
    this.operations = operations;
  }

  @Override
  @Transactional(readOnly = true)
  public DashboardDto getDashboard(String login, String ribOrNull) {
    AppUser user = users.findByLogin(login).orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));
    if (user.getRole() != Role.CLIENT) {
      throw new BusinessException("Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur");
    }
    Client c = user.getClient();
    List<BankAccount> accs = accounts.findByClientOrderByLastMovementAtDesc(c);
    if (accs.isEmpty()) {
      return DashboardDto.builder().accounts(List.of()).selectedAccount(null).lastOperations(List.of()).build();
    }

    BankAccount selected;
    if (ribOrNull != null && !ribOrNull.isBlank()) {
      selected = accs.stream().filter(a -> a.getRib().equals(ribOrNull)).findFirst()
          .orElseThrow(() -> new NotFoundException("Compte introuvable"));
    } else {
      selected = accs.get(0); // most recently moved
    }

    Page<Operation> last = operations.findByBankAccount_IdOrderByOccurredAtDesc(selected.getId(),
        PageRequest.of(0, 10));

    return DashboardDto.builder()
        .accounts(accs.stream().map(this::toAccountDto).toList())
        .selectedAccount(toAccountDto(selected))
        .lastOperations(last.getContent().stream().map(this::toOperationDto).toList())
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public PagedOperationsDto getOperations(String login, String rib, int page, int size) {
    AppUser user = users.findByLogin(login).orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));
    if (user.getRole() != Role.CLIENT) {
      throw new BusinessException("Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur");
    }
    BankAccount acc = accounts.findByRib(rib).orElseThrow(() -> new NotFoundException("Compte introuvable"));
    if (!acc.getClient().getId().equals(user.getClient().getId())) {
      throw new BusinessException("Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur");
    }
    Page<Operation> p = operations.findByBankAccount_IdOrderByOccurredAtDesc(acc.getId(),
        PageRequest.of(page, size));

    return PagedOperationsDto.builder()
        .items(p.getContent().stream().map(this::toOperationDto).toList())
        .page(p.getNumber())
        .size(p.getSize())
        .totalElements(p.getTotalElements())
        .totalPages(p.getTotalPages())
        .build();
  }

  @Override
  @Transactional
  public void transfer(String login, TransferRequest req) {
    AppUser user = users.findByLogin(login).orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));
    if (user.getRole() != Role.CLIENT) {
      throw new BusinessException("Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur");
    }
    if (!RibValidator.isValid(req.getFromRib()) || !RibValidator.isValid(req.getToRib())) {
      throw new BusinessException("Le RIB doit être un RIB valide");
    }

    BankAccount from = accounts.findByRib(req.getFromRib()).orElseThrow(() -> new NotFoundException("Compte source introuvable"));
    if (!from.getClient().getId().equals(user.getClient().getId())) {
      throw new BusinessException("Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur");
    }

    BankAccount to = accounts.findByRib(req.getToRib()).orElseThrow(() -> new NotFoundException("Compte destinataire introuvable"));

    // RG_11: not blocked or closed
    if (from.getStatus() == AccountStatus.BLOQUE || from.getStatus() == AccountStatus.CLOTURE) {
      throw new BusinessException("Le compte bancaire ne doit pas être bloqué ou clôturé");
    }
    // RG_12
    if (from.getBalance().compareTo(req.getAmount()) < 0) {
      throw new BusinessException("Le solde de compte doit être supérieur au montant du virement");
    }

    Instant now = Instant.now();
    BigDecimal amt = req.getAmount();

    // RG_13 debit
    from.setBalance(from.getBalance().subtract(amt));
    from.setLastMovementAt(now);

    // RG_14 credit
    to.setBalance(to.getBalance().add(amt));
    to.setLastMovementAt(now);

    // RG_15 trace both ops with exact dates
    operations.save(Operation.builder()
        .bankAccount(from)
        .type(OperationType.DEBIT)
        .amount(amt)
        .label("Virement vers " + req.getToRib() + " - " + req.getMotif())
        .occurredAt(now)
        .build());

    operations.save(Operation.builder()
        .bankAccount(to)
        .type(OperationType.CREDIT)
        .amount(amt)
        .label("Virement en votre faveur de " + from.getRib() + " - " + req.getMotif())
        .occurredAt(now)
        .build());
  }

  private AccountDto toAccountDto(BankAccount a) {
    return AccountDto.builder()
        .rib(a.getRib())
        .balance(a.getBalance())
        .status(a.getStatus().name())
        .lastMovementAt(ISO.format(a.getLastMovementAt()))
        .build();
  }

  private OperationDto toOperationDto(Operation o) {
    return OperationDto.builder()
        .label(o.getLabel())
        .type(o.getType().name())
        .amount(o.getAmount())
        .occurredAt(ISO.format(o.getOccurredAt()))
        .build();
  }
}
