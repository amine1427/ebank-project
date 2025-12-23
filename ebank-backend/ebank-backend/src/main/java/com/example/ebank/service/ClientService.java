package com.example.ebank.service;

import com.example.ebank.dto.DashboardDto;
import com.example.ebank.dto.PagedOperationsDto;
import com.example.ebank.dto.TransferRequest;

public interface ClientService {
  DashboardDto getDashboard(String login, String ribOrNull);
  PagedOperationsDto getOperations(String login, String rib, int page, int size);
  void transfer(String login, TransferRequest req);
}
