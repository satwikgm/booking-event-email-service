package com.email.controller;

import com.email.service.EmailService;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Controller("/test")
@RequiredArgsConstructor
public class EmailTestController {

    private final EmailService emailService;

    @Get("/email")
    public Mono<String> testEmail(
            @QueryValue String to,
            @QueryValue(defaultValue = "Booking Test") String subject,
            @QueryValue(defaultValue = "Booking Test Email") String content
    ) {
        return emailService.sendEmail(to, subject, content)
                .thenReturn("Test Email Sent to: " + to)
                .onErrorResume(e -> Mono.just("Failed to send email: " + e.getMessage()));
    }
}
