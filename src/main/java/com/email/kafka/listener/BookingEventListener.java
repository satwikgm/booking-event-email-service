package com.email.kafka.listener;

import com.email.dto.BookingEvent;
import com.email.service.EmailService;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.Topic;
import jakarta.inject.Singleton;
import lombok.RequiredArgsConstructor;

@KafkaListener(groupId = "emailservice")
@Singleton
@RequiredArgsConstructor
public class BookingEventListener {

    private final EmailService emailService;

    @Topic("booking-events")
    public void onBookingEvent(BookingEvent event) {

        if ("CONFIRMED".equals(event.getType())
            && event.getEmail() != null) {

            String subject = "Your Booking is Confirmed";
            String body = String.format(
                    "Hi, \n\n Your Ticket for event %s (seat %s) is confirmed!" +
                            "Ticket Id: %s\n\n Enjoy !!",
                    event.getEventId(), event.getSeatNumber(), event.getTicketId()
            );
            emailService.sendEmail(
                    event.getEmail(),
                    subject,
                    body
            ).subscribe();
        }
    }
}
