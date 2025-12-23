package com.example.ebank.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "clients",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_client_identity", columnNames = "identityNumber"),
        @UniqueConstraint(name = "uk_client_email", columnNames = "email")
    })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Client {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 80)
  private String firstName;

  @Column(nullable = false, length = 80)
  private String lastName;

  @Column(nullable = false, length = 30)
  private String identityNumber;

  @Column(nullable = false)
  private LocalDate birthDate;

  @Column(nullable = false, length = 150)
  private String email;

  @Column(nullable = false, length = 250)
  private String postalAddress;
}
