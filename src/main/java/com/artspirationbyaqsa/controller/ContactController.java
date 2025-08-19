package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.service.EmailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    @Autowired
    private EmailService emailService;

    @GetMapping("/contact")
    public String showContactForm(Model model) {
        if (!model.containsAttribute("contactForm")) {
            model.addAttribute("contactForm", new ContactForm());
        }
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContactForm(@Valid @ModelAttribute("contactForm") ContactForm form,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes) {

        log.info("=== CONTACT FORM SUBMISSION ===");
        log.info("Name: {}", form.getName());
        log.info("Email: {}", form.getEmail());
        log.info("Subject: {}", form.getSubject());

        if (bindingResult.hasErrors()) {
            log.warn("Contact form has validation errors: {}", bindingResult.getAllErrors());
            return "contact";
        }

        try {
            // Try to send email, but don't fail if email service is not configured
            try {
                emailService.sendContactEmail(form);
                log.info("✅ Contact email sent successfully");

                redirectAttributes.addFlashAttribute("successMessage",
                        "Thank you for your message! I'll get back to you within 24 hours.");
            } catch (Exception emailError) {
                log.warn("❌ Email service failed, but logging contact form submission: {}", emailError.getMessage());

                // Log the contact form details for manual follow-up
                log.info("=== CONTACT FORM DETAILS (EMAIL FAILED) ===");
                log.info("Name: {}", form.getName());
                log.info("Email: {}", form.getEmail());
                log.info("Phone: {}", form.getPhone());
                log.info("Subject: {}", form.getSubject());
                log.info("Message: {}", form.getMessage());
                log.info("=== END CONTACT FORM DETAILS ===");

                // Still show success to user, but mention direct email as backup
                redirectAttributes.addFlashAttribute("successMessage",
                        "Thank you for your message! I've received your contact form. " +
                                "I'll get back to you within 24 hours. If urgent, you can also email me directly at artspirationbyaqsa@gmail.com");
            }

        } catch (Exception e) {
            log.error("❌ Unexpected error processing contact form", e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Sorry, there was an error sending your message. Please try again or email me directly at artspirationbyaqsa@gmail.com");
        }

        return "redirect:/contact";
    }

    // Inner class for the contact form
    public static class ContactForm {

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        private String email;

        private String phone;

        @NotBlank(message = "Subject is required")
        @Size(min = 3, max = 200, message = "Subject must be between 3 and 200 characters")
        private String subject;

        @NotBlank(message = "Message is required")
        @Size(min = 10, max = 2000, message = "Message must be between 10 and 2000 characters")
        private String message;

        // Constructors
        public ContactForm() {}

        public ContactForm(String name, String email, String subject, String message) {
            this.name = name;
            this.email = email;
            this.subject = subject;
            this.message = message;
        }

        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}