package com.example.ebank.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class AuthResponse {
  private String token;
  private long expiresInSeconds;
  private String role;
  private String login;
}
