package com.snippet.gig.service.email;

import com.snippet.gig.request.SendEmailRequest;

public interface IEmailService {
    void sendEmail(SendEmailRequest request);
}
