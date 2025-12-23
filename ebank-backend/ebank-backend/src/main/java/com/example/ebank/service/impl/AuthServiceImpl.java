package com.example.ebank.service.impl;

import com.example.ebank.domain.AppUser;
import com.example.ebank.dto.AuthRequest;
import com.example.ebank.dto.AuthResponse;
import com.example.ebank.dto.ChangePasswordRequest;
import com.example.ebank.exception.BusinessException;
import com.example.ebank.repo.AppUserRepository;
import com.example.ebank.security.JwtProperties;
import com.example.ebank.security.JwtService;
import com.example.ebank.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

  private final AuthenticationManager authManager;
  private final AppUserRepository users;
  private final JwtService jwtService;
  private final JwtProperties props;
  private final PasswordEncoder encoder;

  public AuthServiceImpl(AuthenticationManager authManager, AppUserRepository users, JwtService jwtService, JwtProperties props, PasswordEncoder encoder) {
    this.authManager = authManager;
    this.users = users;
    this.jwtService = jwtService;
    this.props = props;
    this.encoder = encoder;
  }

  @Override
  public AuthResponse login(AuthRequest req) {
    try {
      authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getLogin(), req.getPassword()));
    } catch (Exception e) {
      // RG_2
      throw new BusinessException("Login ou mot de passe erronés");
    }
    AppUser user = users.findByLogin(req.getLogin()).orElseThrow(() -> new BusinessException("Login ou mot de passe erronés"));
    String token = jwtService.generateToken(user);
    return AuthResponse.builder()
        .token(token)
        .expiresInSeconds(props.expirationSeconds())
        .role(user.getRole().name())
        .login(user.getLogin())
        .build();
  }

  @Override
  @Transactional
  public void changePassword(String login, ChangePasswordRequest req) {
    AppUser user = users.findByLogin(login).orElseThrow(() -> new BusinessException("Login ou mot de passe erronés"));
    if (!encoder.matches(req.getCurrentPassword(), user.getPasswordHash())) {
      throw new BusinessException("Login ou mot de passe erronés");
    }
    user.setPasswordHash(encoder.encode(req.getNewPassword()));
  }
}
