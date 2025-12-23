package com.example.ebank.service;

public interface MailService {
  void sendCredentials(String toEmail, String login, String tempPassword);
}
