package com.snippet.gig.service.email;

import com.snippet.gig.requestDto.SendEmailRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AsyncMailSender {
    private final JavaMailSender javaMailSender;

    @Async
    public void send(SendEmailRequest request) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(request.getTo());
            mail.setSubject(request.getSubject());
            mail.setText(request.getBody());
            javaMailSender.send(mail);
        } catch (Exception e) {
            log.error("Could not send email to {}: {}", request.getTo(), e.getMessage());
        }
    }
}
