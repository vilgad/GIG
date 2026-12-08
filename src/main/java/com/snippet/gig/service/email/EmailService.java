package com.snippet.gig.service.email;

import com.snippet.gig.requestDto.SendEmailRequest;
import com.snippet.gig.utils.AfterCommit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService implements IEmailService {
    private final AsyncMailSender mailSender;

    @Override
    public void sendEmail(SendEmailRequest request) {
        SendEmailRequest copy = new SendEmailRequest(request.getTo(), request.getSubject(), request.getBody());
        AfterCommit.run(() -> mailSender.send(copy));
    }
}
