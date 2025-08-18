package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.controller.ContactController.ContactForm;
import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Email service for sending notifications
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final String BUSINESS_EMAIL = "Artspirationbyaqsa@gmail.com";

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Send booking confirmation email to customer
     */
    public void sendBookingConfirmationEmail(BookingRequest booking) {
        try {
            String subject = "Booking Confirmation - " + booking.getEventType() + " Event";
            String content = String.format("""
                Dear %s,
                
                Your booking has been confirmed! Here are the details:
                
                Event Type: %s
                Date: %s
                Guests: %d
                Location: %s
                Estimated Price: $%.2f
                
                We'll contact you soon with further details.
                
                Best regards,
                Aqsa
                Artspiration by Aqsa
                """,
                    booking.getCustomerName(),
                    booking.getEventType(),
                    booking.getEventDate(),
                    booking.getGuestCount(),
                    booking.getLocation(),
                    booking.getEstimatedPrice()
            );

            sendEmail(booking.getCustomerEmail(), subject, content);
            log.info("✅ Booking confirmation email sent to {}", booking.getCustomerEmail());

        } catch (Exception e) {
            log.error("❌ Failed to send booking confirmation email to {}", booking.getCustomerEmail(), e);
            throw new RuntimeException("Failed to send booking confirmation email", e);
        }
    }

    /**
     * Send contact form email to business
     */
    public void sendContactEmail(ContactForm form) {
        try {
            // Send to business
            String businessSubject = "Contact Form: " + form.getSubject();
            String businessContent = String.format("""
                New contact form submission:
                
                Name: %s
                Email: %s
                Phone: %s
                Subject: %s
                
                Message:
                %s
                
                ---
                Sent from Artspiration by Aqsa website
                Reply directly to this email to respond to the customer.
                """,
                    form.getName(),
                    form.getEmail(),
                    form.getPhone() != null ? form.getPhone() : "Not provided",
                    form.getSubject(),
                    form.getMessage()
            );

            sendEmailWithReplyTo(BUSINESS_EMAIL, businessSubject, businessContent, form.getEmail());
            log.info("✅ Contact form email sent to business from {}", form.getEmail());

            // Send confirmation to customer
            sendContactConfirmationEmail(form);

        } catch (Exception e) {
            log.error("❌ Failed to send contact form email from {}", form.getEmail(), e);
            throw new RuntimeException("Failed to send contact form email", e);
        }
    }

    /**
     * Send confirmation email to customer who submitted contact form
     */
    private void sendContactConfirmationEmail(ContactForm form) {
        try {
            String subject = "Thank you for contacting Artspiration by Aqsa";
            String content = String.format("""
                Dear %s,
                
                Thank you for reaching out! I've received your message about "%s" 
                and will get back to you within 24 hours.
                
                If you have any urgent questions, feel free to email me directly 
                at %s.
                
                Best regards,
                Aqsa
                Artspiration by Aqsa
                """,
                    form.getName(),
                    form.getSubject(),
                    BUSINESS_EMAIL
            );

            sendEmail(form.getEmail(), subject, content);
            log.info("✅ Contact confirmation email sent to {}", form.getEmail());

        } catch (Exception e) {
            log.error("❌ Failed to send contact confirmation email to {}", form.getEmail(), e);
            // Don't throw exception for confirmation emails - business email is more important
        }
    }

    /**
     * Send custom artwork confirmation email to customer
     */
    public void sendCustomArtConfirmationEmail(com.artspirationbyaqsa.model.CustomArtworkRequest request) {
        try {
            String subject = "Custom Artwork Request Accepted - Artspiration by Aqsa";
            String content = String.format("""
                Dear %s,
                
                Great news! I've accepted your custom artwork request and am excited to work with you.
                
                Project Details:
                - Size: %s
                - Description: %s
                - Materials: %s
                - Needed By: %s
                
                I'll be in touch soon with next steps, timeline, and pricing details.
                
                Best regards,
                Aqsa
                Artspiration by Aqsa
                %s
                """,
                    request.getFullName(),
                    request.getSize(),
                    request.getDescription(),
                    request.getMaterials() != null ? String.join(", ", request.getMaterials()) : "To be discussed",
                    request.getNeededBy() != null ? request.getNeededBy().toString() : "Flexible",
                    BUSINESS_EMAIL
            );

            sendEmail(request.getEmail(), subject, content);
            log.info("✅ Custom art confirmation email sent to {}", request.getEmail());

        } catch (Exception e) {
            log.error("❌ Failed to send custom art confirmation email to {}", request.getEmail(), e);
            throw new RuntimeException("Failed to send custom art confirmation email", e);
        }
    }

    /**
     * Send custom artwork quote email to customer
     */
    public void sendCustomArtQuoteEmail(com.artspirationbyaqsa.model.CustomArtworkRequest request, String quoteDetails) {
        try {
            String subject = "Custom Artwork Quote - Artspiration by Aqsa";
            String content = String.format("""
                Dear %s,
                
                Thank you for your patience! I've prepared a quote for your custom artwork project.
                
                Project Details:
                - Size: %s
                - Description: %s
                - Materials: %s
                - Needed By: %s
                
                Quote Details:
                %s
                
                Please let me know if you'd like to proceed or if you have any questions.
                I'm excited to bring your vision to life!
                
                Best regards,
                Aqsa
                Artspiration by Aqsa
                %s
                """,
                    request.getFullName(),
                    request.getSize(),
                    request.getDescription(),
                    request.getMaterials() != null ? String.join(", ", request.getMaterials()) : "To be discussed",
                    request.getNeededBy() != null ? request.getNeededBy().toString() : "Flexible",
                    quoteDetails,
                    BUSINESS_EMAIL
            );

            sendEmail(request.getEmail(), subject, content);
            log.info("✅ Custom art quote email sent to {}", request.getEmail());

        } catch (Exception e) {
            log.error("❌ Failed to send custom art quote email to {}", request.getEmail(), e);
            throw new RuntimeException("Failed to send custom art quote email", e);
        }
    }

    /**
     * Helper method to send email
     */
    private void sendEmail(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);

        mailSender.send(message);
        log.debug("Email sent: {} -> {}", fromEmail, to);
    }

    /**
     * Helper method to send email with custom reply-to
     */
    private void sendEmailWithReplyTo(String to, String subject, String content, String replyTo) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        message.setReplyTo(replyTo);

        mailSender.send(message);
        log.debug("Email sent with reply-to: {} -> {} (reply-to: {})", fromEmail, to, replyTo);
    }

    /**
     * Send order confirmation email to customer
     */
    public void sendOrderConfirmationEmail(Order order) {
        try {
            String subject = "Order Confirmation - Artspiration by Aqsa";
            String content = String.format("""
                Dear %s,
                
                Thank you for your order! Here are the details:
                
                Product: %s
                Total Amount: $%.2f
                Order ID: #%d
                
                We'll process your order and keep you updated on the progress.
                
                Best regards,
                Aqsa
                Artspiration by Aqsa
                """,
                    order.getCustomerName(),
                    order.getProduct() != null ? order.getProduct().getTitle() : "Custom Order",
                    order.getTotalAmount(),
                    order.getId()
            );

            sendEmail(order.getCustomerEmail(), subject, content);
            log.info("✅ Order confirmation email sent to {}", order.getCustomerEmail());

        } catch (Exception e) {
            log.error("❌ Failed to send order confirmation email to {}", order.getCustomerEmail(), e);
            throw new RuntimeException("Failed to send order confirmation email", e);
        }
    }

    /**
     * Send custom order confirmation email to customer
     */
    public void sendCustomOrderConfirmationEmail(Order order) {
        try {
            String subject = "Custom Art Order Confirmed - Artspiration by Aqsa";
            String content = String.format("""
                Dear %s,
                
                Wonderful! Your custom art order has been confirmed and I'm excited to create something beautiful for you.
                
                Order Details:
                - Order ID: #%d
                - Total Amount: $%.2f
                - Product: %s
                
                What happens next:
                1. I'll review your requirements and may contact you for any clarifications
                2. I'll begin creating your custom piece
                3. You'll receive progress updates along the way
                4. Once complete, I'll arrange delivery
                
                Thank you for choosing Artspiration by Aqsa for your custom artwork!
                
                Best regards,
                Aqsa
                Artspiration by Aqsa
                %s
                """,
                    order.getCustomerName(),
                    order.getId(),
                    order.getTotalAmount(),
                    order.getProduct() != null ? order.getProduct().getTitle() : "Custom Artwork",
                    BUSINESS_EMAIL
            );

            sendEmail(order.getCustomerEmail(), subject, content);
            log.info("✅ Custom order confirmation email sent to {}", order.getCustomerEmail());

        } catch (Exception e) {
            log.error("❌ Failed to send custom order confirmation email to {}", order.getCustomerEmail(), e);
            throw new RuntimeException("Failed to send custom order confirmation email", e);
        }
    }
}