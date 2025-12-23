package com.example.ebank.security;

import com.example.ebank.domain.AppUser;
import com.example.ebank.repo.AppUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
  private final AppUserRepository repo;

  public CustomUserDetailsService(AppUserRepository repo) {
    this.repo = repo;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    AppUser u = repo.findByLogin(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
    return new User(u.getLogin(), u.getPasswordHash(),
        List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name())));
  }
}
