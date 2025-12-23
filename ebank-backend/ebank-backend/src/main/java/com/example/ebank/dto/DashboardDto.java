package com.example.ebank.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data @Builder
public class DashboardDto {
  private List<AccountDto> accounts;
  private AccountDto selectedAccount;
  private List<OperationDto> lastOperations;
}
