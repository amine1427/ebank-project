package com.example.ebank.service;

import com.example.ebank.dto.CreateAccountRequest;
import com.example.ebank.dto.CreateClientRequest;
import com.example.ebank.dto.CreateClientResponse;

public interface AdminService {
  CreateClientResponse createClient(CreateClientRequest req);
  void createAccount(CreateAccountRequest req);
}
