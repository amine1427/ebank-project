package com.example.ebank.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "app_users",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_login", columnNames = "login"),
        @UniqueConstraint(name = "uk_user_email", columnNames = "email")
    })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppUser {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 80)
  private String login;

  @Column(nullable = false, length = 150)
  private String email;

  @Column(nullable = false, length = 200)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private Role role;

  // For CLIENT users we link to a Client entity
  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "client_id")
  private Client client;
}
