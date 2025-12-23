package com.example.ebank.service;

import com.example.ebank.dto.AuthRequest;
import com.example.ebank.dto.AuthResponse;
import com.example.ebank.dto.ChangePasswordRequest;

public interface AuthService {
  AuthResponse login(AuthRequest req);
  void changePassword(String login, ChangePasswordRequest req);
}
