package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.model.CustomArtworkRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.from:noreply@artspirationbyaqsa.com}")
    private String fromEmail;

    @Value("${app.admin.email:admin@artspirationbyaqsa.com}")
    private String adminEmail;

    public void sendBookingConfirmationEmail(BookingRequest booking) {
        log.info("=== EMAIL DEBUG ===");
        log.info("Attempting to send booking confirmation email...");
        log.info("Recipient: {}", booking.getCustomerEmail());
        log.info("Mail sender configured: {}", mailSender != null);

        if (mailSender == null) {
            log.warn("Email service not configured. Would send booking confirmation to: {}", booking.getCustomerEmail());
            log.info("Email content would be:\n{}", buildBookingConfirmationText(booking));
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(booking.getCustomerEmail());
            message.setSubject("Booking Confirmed - Artspiration by Aqsa");
            message.setText(buildBookingConfirmationText(booking));

            log.info("Sending email with subject: {}", message.getSubject());
            log.info("From: {}", fromEmail);
            log.info("To: {}", booking.getCustomerEmail());

            mailSender.send(message);
            log.info("✅ Booking confirmation email sent successfully to: {}", booking.getCustomerEmail());
        } catch (Exception e) {
            log.error("❌ Failed to send booking confirmation email to: {}", booking.getCustomerEmail(), e);
            log.error("Error details: {}", e.getMessage());
        }
    }

    public void sendCustomArtConfirmationEmail(CustomArtworkRequest request) {
        if (mailSender == null) {
            log.warn("Email service not configured. Would send custom art confirmation to: {}", request.getEmail());
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(request.getEmail());
            message.setSubject("Custom Art Request Accepted - Artspiration by Aqsa");
            message.setText(buildCustomArtConfirmationText(request));

            mailSender.send(message);
            log.info("Custom art confirmation email sent to: {}", request.getEmail());
        } catch (Exception e) {
            log.error("Failed to send custom art confirmation email to: {}", request.getEmail(), e);
        }
    }

    public void sendCustomArtQuoteEmail(CustomArtworkRequest request, String quoteDetails) {
        if (mailSender == null) {
            log.warn("Email service not configured. Would send custom art quote to: {}", request.getEmail());
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(request.getEmail());
            message.setSubject("Custom Art Quote - Artspiration by Aqsa");
            message.setText(buildCustomArtQuoteText(request, quoteDetails));

            mailSender.send(message);
            log.info("Custom art quote email sent to: {}", request.getEmail());
        } catch (Exception e) {
            log.error("Failed to send custom art quote email to: {}", request.getEmail(), e);
        }
    }

    private String buildBookingConfirmationText(BookingRequest booking) {
        return String.format("""
            Dear %s,

            Great news! Your event booking request has been confirmed.

            Event Details:
            - Event Type: %s
            - Date: %s
            - Location: %s
            - Guest Count: %d
            - Estimated Price: $%.2f

            What's Next:
            1. We'll contact you within 24-48 hours to discuss final details
            2. A deposit will be required to secure your booking
            3. We'll send you a detailed timeline and preparation checklist

            If you have any questions or need to make changes, please contact us immediately.

            Thank you for choosing Artspiration by Aqsa!

            Best regards,
            Aqsa
            Artspiration by Aqsa
            %s
            """,
                booking.getCustomerName(),
                booking.getEventType(),
                booking.getEventDate(),
                booking.getLocation(),
                booking.getGuestCount(),
                booking.getEstimatedPrice(),
                adminEmail
        );
    }

    private String buildCustomArtConfirmationText(CustomArtworkRequest request) {
        return String.format("""
            Dear %s,

            Wonderful news! I'm excited to accept your custom artwork request.

            Project Details:
            - Size: %s
            - Materials: %s
            - Description: %s
            %s

            What Happens Next:
            1. I'll send you a detailed quote within 24-48 hours
            2. Once you approve the quote, we'll require a 50%% deposit to begin
            3. I'll provide regular progress updates throughout the creation process
            4. Estimated completion time will be included in your quote

            I'm looking forward to creating something beautiful for you!

            Best regards,
            Aqsa
            Artspiration by Aqsa
            %s
            """,
                request.getFullName(),
                request.getSize(),
                request.getMaterials() != null ? String.join(", ", request.getMaterials()) : "To be discussed",
                request.getDescription(),
                request.getNeededBy() != null ? "- Needed by: " + request.getNeededBy() : "",
                adminEmail
        );
    }

    private String buildCustomArtQuoteText(CustomArtworkRequest request, String quoteDetails) {
        return String.format("""
            Dear %s,

            Thank you for your patience! Here's your custom artwork quote:

            %s

            Project Details:
            - Size: %s
            - Materials: %s
            - Description: %s

            To proceed:
            1. Reply to this email to accept the quote
            2. A 50%% deposit will be required to begin work
            3. I'll send you payment instructions once you confirm

            This quote is valid for 30 days. Please let me know if you have any questions!

            Best regards,
            Aqsa
            Artspiration by Aqsa
            %s
            """,
                request.getFullName(),
                quoteDetails,
                request.getSize(),
                request.getMaterials() != null ? String.join(", ", request.getMaterials()) : "To be discussed",
                request.getDescription(),
                adminEmail
        );
    }
}