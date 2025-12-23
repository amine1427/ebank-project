package com.example.ebank.service.impl;

import com.example.ebank.service.MailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Profile("smtp")
public class SmtpMailService implements MailService {

  private final JavaMailSender sender;

  public SmtpMailService(JavaMailSender sender) {
    this.sender = sender;
  }

  @Override
  public void sendCredentials(String toEmail, String login, String tempPassword) {
    SimpleMailMessage msg = new SimpleMailMessage();
    msg.setTo(toEmail);
    msg.setSubject("Vos identifiants eBank");
    msg.setText("Bonjour,\n\nVoici vos identifiants :\nLogin: " + login + "\nMot de passe: " + tempPassword + "\n\nCordialement.");
    sender.send(msg);
    log.info("Credentials email sent to {}", toEmail);
  }
}
