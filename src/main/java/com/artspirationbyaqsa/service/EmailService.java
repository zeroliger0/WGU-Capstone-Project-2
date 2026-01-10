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

    @Value("${spring.mail.from:${spring.mail.username}}")
    private String mailFromAddress;

    /**
     * Send booking confirmation email to customer
     */
    public void sendBookingConfirmationEmail(BookingRequest booking) {
        try {
            String subject = "Booking Confirmation - " + booking.getServiceType() + " for " + booking.getOccasion() + " Event";
            String content = String.format("""
                Dear %s,
                
                Your booking has been confirmed! Here are the details:
                
                Service Type: %s
                Occasion: %s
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
                    booking.getServiceType(),
                    booking.getOccasion(),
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
        log.info("=== ATTEMPTING TO SEND CONTACT EMAIL ===");
        log.info("From: {}", form.getEmail());
        log.info("To: {}", BUSINESS_EMAIL);
        log.info("Subject: {}", form.getSubject());
        log.info("Configured from email: {}", fromEmail);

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
            log.error("❌ Failed to send contact form email from {} to {}: {}",
                    form.getEmail(), BUSINESS_EMAIL, e.getMessage(), e);
            log.error("Email configuration - fromEmail: {}, host: smtp.gmail.com", fromEmail);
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
     * Send order confirmation email to customer
     */
    public void sendOrderConfirmationEmail(Order order) {
        try {
            log.info("=== Sending Order Confirmation Email ===");
            log.info("Order ID: {}", order.getId());
            log.info("Customer: {}", order.getCustomerName());
            log.info("Email: {}", order.getCustomerEmail());
            log.info("Order Status: {}", order.getStatus());
            log.info("Total Amount: ${}", order.getTotalAmount());

            boolean isPaypalOrder = order.getNotes() != null && order.getNotes().contains("PayPal Transaction ID");
            boolean isManualPayment = !isPaypalOrder;

            String subject;
            String content;

            if (isPaypalOrder) {
                // PayPal payment completed
                subject = "Order Confirmed & Payment Received - Artspiration by Aqsa";
                content = String.format("""
                    Dear %s,
                    
                    Wonderful! Your order has been confirmed and your payment has been successfully processed through PayPal.
                    
                    ORDER DETAILS:
                    Order ID: #%d
                    Product: %s
                    Quantity: %d
                    Total Amount: $%.2f
                    Status: CONFIRMED & PAID
                    
                    SHIPPING INFORMATION:
                    %s
                    
                    Your artwork will be carefully prepared and shipped to you. You'll receive tracking information once your order ships.
                    
                    Thank you for choosing Artspiration by Aqsa! I'm excited to share this beautiful piece with you.
                    
                    Best regards,
                    Aqsa
                    Artspiration by Aqsa
                    %s
                    
                    Questions? Reply to this email or contact me directly.
                    """,
                        order.getCustomerName(),
                        order.getId(),
                        order.getProduct() != null ? order.getProduct().getTitle() : "Custom Order",
                        order.getQuantity(),
                        order.getTotalAmount(),
                        order.getShippingAddress() != null ? order.getShippingAddress() : "Address to be confirmed",
                        BUSINESS_EMAIL
                );
            } else {
                // Manual payment - send payment instructions
                subject = "Order Received - Payment Instructions Inside - Artspiration by Aqsa";
                content = String.format("""
                    Dear %s,
                    
                    Thank you for your order! I've received your request and I'm excited to create this beautiful piece for you.
                    
                    ORDER DETAILS:
                    Order ID: #%d
                    Product: %s
                    Quantity: %d
                    Total Amount: $%.2f
                    Status: PENDING PAYMENT
                    
                    SHIPPING INFORMATION:
                    %s
                    
                    PAYMENT INSTRUCTIONS:
                    To complete your order, please send payment using one of these methods:
                    
                    💳 PREFERRED: Venmo
                    Send $%.2f to: @AqsaArt
                    Include your order ID (#%d) in the memo
                    
                    💳 ALTERNATIVE: Zelle
                    Send $%.2f to: %s
                    Include your order ID (#%d) in the memo
                    
                    💳 PayPal (if you prefer)
                    Send $%.2f to: %s
                    Use "Friends & Family" to avoid fees
                    Include your order ID (#%d) in the note
                    
                    Once payment is received, I'll confirm your order and begin preparing your artwork for shipment.
                    
                    WHAT HAPPENS NEXT:
                    1. Send payment using one of the methods above
                    2. I'll confirm receipt and update your order status
                    3. Your artwork will be carefully prepared and packaged
                    4. You'll receive tracking information when it ships
                    
                    Please send payment within 48 hours to secure your order. If you have any questions or need alternative payment arrangements, just reply to this email.
                    
                    Thank you for supporting handcrafted art!
                    
                    Best regards,
                    Aqsa
                    Artspiration by Aqsa
                    %s
                    
                    Questions? Reply to this email or contact me directly.
                    """,
                        order.getCustomerName(),
                        order.getId(),
                        order.getProduct() != null ? order.getProduct().getTitle() : "Custom Order",
                        order.getQuantity(),
                        order.getTotalAmount(),
                        order.getShippingAddress() != null ? order.getShippingAddress() : "Address to be confirmed",
                        order.getTotalAmount(), // Venmo amount
                        order.getId(), // Venmo memo
                        order.getTotalAmount(), // Zelle amount
                        BUSINESS_EMAIL, // Zelle email
                        order.getId(), // Zelle memo
                        order.getTotalAmount(), // PayPal amount
                        BUSINESS_EMAIL, // PayPal email
                        order.getId(), // PayPal note
                        BUSINESS_EMAIL
                );
            }

            sendEmail(order.getCustomerEmail(), subject, content);
            log.info("✅ Order confirmation email sent successfully to {}", order.getCustomerEmail());

            // Also send a copy to business for manual payment orders
            if (isManualPayment) {
                sendOrderNotificationToBusiness(order);
            }

        } catch (Exception e) {
            log.warn("❌ Failed to send order confirmation email to {} - continuing anyway: {}",
                    order.getCustomerEmail(), e.getMessage());
            // Don't throw exception - log error but continue processing
            log.info("Email service failed, but order was still processed successfully");
        }
    }

    /**
     * Send order notification to business email
     */
    private void sendOrderNotificationToBusiness(Order order) {
        try {
            String subject = "New Order Received - #" + order.getId();
            String content = String.format("""
                New order received on the website:
                
                ORDER DETAILS:
                Order ID: #%d
                Customer: %s
                Email: %s
                Phone: %s
                Product: %s
                Quantity: %d
                Total: $%.2f
                Status: %s
                
                SHIPPING ADDRESS:
                %s
                
                NOTES:
                %s
                
                NEXT STEPS:
                - Customer has been sent payment instructions
                - Monitor for payment confirmation
                - Prepare artwork once payment received
                
                Customer email: %s
                """,
                    order.getId(),
                    order.getCustomerName(),
                    order.getCustomerEmail(),
                    order.getCustomerPhone() != null ? order.getCustomerPhone() : "Not provided",
                    order.getProduct() != null ? order.getProduct().getTitle() : "Custom Order",
                    order.getQuantity(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    order.getShippingAddress() != null ? order.getShippingAddress() : "Not provided",
                    order.getNotes() != null ? order.getNotes() : "None",
                    order.getCustomerEmail()
            );

            sendEmailWithReplyTo(BUSINESS_EMAIL, subject, content, order.getCustomerEmail());
            log.info("✅ Order notification sent to business for order {}", order.getId());

        } catch (Exception e) {
            log.error("❌ Failed to send order notification to business for order {}", order.getId(), e);
            // Don't throw exception - this is a nice-to-have notification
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

    /**
     * Helper method to send email
     */
    private void sendEmail(String to, String subject, String content) {
        try {
            log.info("=== SENDING EMAIL ===");
            log.info("To: {}", to);
            log.info("Subject: {}", subject);
            log.info("From: {}", fromEmail);

            if (fromEmail == null || fromEmail.trim().isEmpty()) {
                throw new RuntimeException("Email configuration error: fromEmail is not configured");
            }

            String actualFromEmail = mailFromAddress != null && !mailFromAddress.trim().isEmpty()
                    ? mailFromAddress : fromEmail;

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(actualFromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);

            log.info("Attempting to send via JavaMailSender...");
            mailSender.send(message);
            log.info("✅ Email sent successfully: {} -> {}", actualFromEmail, to);

        } catch (Exception e) {
            String actualFromEmail = mailFromAddress != null && !mailFromAddress.trim().isEmpty()
                    ? mailFromAddress : fromEmail;
            log.error("❌ Failed to send email to {}: {}", to, e.getMessage());
            log.error("Email configuration check:");
            log.error("  - fromEmail: {}", actualFromEmail);
            log.error("  - mailSender: {}", mailSender != null ? "configured" : "null");
            log.error("Full error: ", e);
            throw e; // Re-throw to let caller handle
        }
    }

    /**
     * Helper method to send email with custom reply-to
     */
    private void sendEmailWithReplyTo(String to, String subject, String content, String replyTo) {
        try {
            log.debug("Preparing to send email with reply-to: {} -> {} (reply-to: {})", fromEmail, to, replyTo);

            if (fromEmail == null || fromEmail.trim().isEmpty()) {
                throw new RuntimeException("Email configuration error: fromEmail is not configured");
            }

            String actualFromEmail = mailFromAddress != null && !mailFromAddress.trim().isEmpty()
                    ? mailFromAddress : fromEmail;

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(actualFromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            message.setReplyTo(replyTo);

            mailSender.send(message);
            log.debug("✅ Email with reply-to sent successfully: {} -> {} (reply-to: {})", actualFromEmail, to, replyTo);

        } catch (Exception e) {
            log.error("❌ Failed to send email with reply-to to {}: {}", to, e.getMessage(), e);
            throw e; // Re-throw to let caller handle
        }
    }
}