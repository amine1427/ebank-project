package com.example.ebank.service.impl;

import com.example.ebank.service.MailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Profile("dev")
public class DevMailService implements MailService {
  @Override
  public void sendCredentials(String toEmail, String login, String tempPassword) {
    // RG_7: in dev we "send" by logging (no SMTP needed tonight)
    log.info("[DEV-MAIL] To={} | Login={} | TempPassword={}", toEmail, login, tempPassword);
  }
}
