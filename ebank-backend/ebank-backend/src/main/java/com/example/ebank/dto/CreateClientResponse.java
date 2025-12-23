package com.example.ebank.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class CreateClientResponse {
  private Long clientId;
  private String login;
  private String temporaryPassword;
}
