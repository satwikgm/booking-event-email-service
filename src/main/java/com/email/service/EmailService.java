package com.email.service;

import io.micronaut.context.annotation.Value;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.MediaType;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import reactor.core.publisher.Mono;

@Singleton
public class EmailService {

    @Value("${sendgrid.api-key}")
    private String apiKey;

    @Value("${sendgrid.sender}")
    private String fromEmail;

    @Inject
    @Client("/")
    HttpClient httpClient;

    private static final String SENDGRID_API = "https://api.sendgrid.com/v3/mail/send";

    public Mono<Void> sendEmail(String to, String subject, String content) {

        String body = """
                {
                  "personalizations": [{
                    "to": [{ "email": "%s" }],
                    "subject": "%s"
                  }],
                  "from": { "email": "%s" },
                  "content": [{
                    "type": "text/plain",
                    "value": "%s"
                  }]
                }
                """.formatted(to, subject, fromEmail, content);

        HttpRequest<?> request = HttpRequest.POST(SENDGRID_API, body)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + apiKey);

//        return Mono.from(httpClient.exchange(request)).then();

        return Mono.from(httpClient.exchange(request, String.class))
                .doOnError(error -> {
                    System.err.println("SendGrid Email error: " + error.getMessage());
                    if (error instanceof HttpClientResponseException ex) {
                        System.err.println("Body: " + ex.getResponse().getBody(String.class).orElse("no body"));
                    }
                })
                .then();

    }
}
