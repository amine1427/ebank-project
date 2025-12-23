package com.example.ebank.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data @Builder
public class AccountDto {
  private String rib;
  private BigDecimal balance;
  private String status;
  private String lastMovementAt;
}
