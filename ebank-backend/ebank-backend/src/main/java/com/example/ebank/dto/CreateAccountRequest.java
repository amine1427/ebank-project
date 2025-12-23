package com.example.ebank.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateAccountRequest {
  @NotBlank
  private String rib;

  @NotBlank
  private String clientIdentityNumber;
}
