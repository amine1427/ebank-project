package com.example.ebank.web;

import com.example.ebank.dto.DashboardDto;
import com.example.ebank.dto.PagedOperationsDto;
import com.example.ebank.dto.TransferRequest;
import com.example.ebank.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/client")
@PreAuthorize("hasRole('CLIENT')")
public class ClientController {

  private final ClientService clientService;

  public ClientController(ClientService clientService) {
    this.clientService = clientService;
  }

  @GetMapping("/dashboard")
  public ResponseEntity<DashboardDto> dashboard(Authentication auth,
                                                @RequestParam(name = "rib", required = false) String rib) {
    return ResponseEntity.ok(clientService.getDashboard(auth.getName(), rib));
  }

  @GetMapping("/accounts/{rib}/operations")
  public ResponseEntity<PagedOperationsDto> operations(Authentication auth,
                                                       @PathVariable String rib,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
    return ResponseEntity.ok(clientService.getOperations(auth.getName(), rib, page, size));
  }

  @PostMapping("/transfer")
  public ResponseEntity<Void> transfer(Authentication auth, @Valid @RequestBody TransferRequest req) {
    clientService.transfer(auth.getName(), req);
    return ResponseEntity.noContent().build();
  }
}
