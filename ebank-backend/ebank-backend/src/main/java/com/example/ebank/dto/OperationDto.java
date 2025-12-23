package com.example.ebank.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data @Builder
public class OperationDto {
  private String label;
  private String type;
  private String occurredAt;
  private BigDecimal amount;
}
