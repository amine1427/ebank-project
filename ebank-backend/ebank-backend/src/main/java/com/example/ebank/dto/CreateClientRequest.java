package com.example.ebank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateClientRequest {
  @NotBlank
  private String firstName;

  @NotBlank
  private String lastName;

  @NotBlank
  private String identityNumber;

  @NotNull
  private LocalDate birthDate;

  @NotBlank @Email
  private String email;

  @NotBlank
  private String postalAddress;
}
