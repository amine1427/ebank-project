package com.example.ebank.web;

import com.example.ebank.dto.CreateAccountRequest;
import com.example.ebank.dto.CreateClientRequest;
import com.example.ebank.dto.CreateClientResponse;
import com.example.ebank.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('AGENT_GUICHET')")
public class AdminController {

  private final AdminService adminService;

  public AdminController(AdminService adminService) {
    this.adminService = adminService;
  }

  @PostMapping("/clients")
  public ResponseEntity<CreateClientResponse> createClient(@Valid @RequestBody CreateClientRequest req) {
    return ResponseEntity.ok(adminService.createClient(req));
  }

  @PostMapping("/accounts")
  public ResponseEntity<Void> createAccount(@Valid @RequestBody CreateAccountRequest req) {
    adminService.createAccount(req);
    return ResponseEntity.noContent().build();
  }
}
