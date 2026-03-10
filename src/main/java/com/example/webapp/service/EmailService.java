package com.example.webapp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

   public void sendEmail(String to, String subject, String body) {
    try {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
		message.setFrom("rajibdey1808@gmail.com");


        mailSender.send(message);
        System.out.println("Mail sent successfully to: " + to);
    } catch (Exception e) {
        System.err.println("Email sending failed: " + e.getMessage());
    }
}

}
