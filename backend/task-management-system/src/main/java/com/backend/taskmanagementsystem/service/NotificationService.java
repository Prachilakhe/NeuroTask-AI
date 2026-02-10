package com.backend.taskmanagementsystem.service;

import com.backend.taskmanagementsystem.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;

    @Autowired
    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmailNotification(User user) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false);
            helper.setTo(user.getEmail());
            helper.setSubject("Task Manager Notification");
            helper.setText("This is a smart notification from NeuroTask about your task productivity.", false);
            helper.setFrom("taskmanager.noreply@gmail.com"); // must match application.properties

            mailSender.send(message);
            System.out.println("✅ Email sent to: " + user.getEmail());
        } catch (MessagingException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to send email notification");
        }
    }

    public void sendPushNotification(User user) {
        // TODO: Integrate Firebase Cloud Messaging (for now, simulate)
        System.out.println("📲 Push notification to user: " + user.getUsername());
    }
}
