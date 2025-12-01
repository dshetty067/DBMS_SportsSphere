package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.Event;
import com.SportsSpherePortal.Util.EventFormatterUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String message) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(to);
        mailMessage.setSubject(subject);
        mailMessage.setText(message);
        mailSender.send(mailMessage);
    }

    public void sendEventEmail(String to, Event event, String action) {
        String subject = "Event " + action + ": " + event.getTitle();
        String message = EventFormatterUtil.formatEventDetails(event);
        sendEmail(to, subject, message);
    }
}
