package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.repository.OrderRepository;
import com.artspirationbyaqsa.service.BookingService;
import com.artspirationbyaqsa.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/bookings")
@RequiredArgsConstructor
public class AdminBookingController {

    private final OrderRepository orderRepository;
    private final BookingService bookingService;
    private final EmailService emailService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("bookings", bookingService.findAll());
        model.addAttribute("pageTitle", "Manage Bookings - Admin");
        return "admin/bookings";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return bookingService.findById(id)
                .map(booking -> {
                    model.addAttribute("booking", booking);
                    model.addAttribute("pageTitle", "Booking #" + id + " - Admin");
                    return "admin/booking-detail";  // Use the existing template
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("errorMessage", "Booking not found.");
                    return "redirect:/admin/bookings";
                });
    }

    @PostMapping("/{id}/confirm")
    public String confirmPost(@PathVariable Long id, RedirectAttributes ra) {
        System.out.println("🚀 Confirm button clicked for booking ID: " + id);
        try {
            // Update status to CONFIRMED and send email
            BookingRequest booking = bookingService.updateStatus(id, BookingRequest.BookingStatus.CONFIRMED);
            System.out.println("📝 Status updated to: " + booking.getStatus());

            emailService.sendBookingConfirmationEmail(booking);

            ra.addFlashAttribute("successMessage",
                    "Booking confirmed and confirmation email sent to " + booking.getCustomerEmail());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            ra.addFlashAttribute("errorMessage", "Error confirming booking: " + e.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        if (bookingService.findById(id).isPresent()) {
            bookingService.deleteById(id);
            ra.addFlashAttribute("successMessage", "Booking deleted.");
        } else {
            ra.addFlashAttribute("errorMessage", "Booking not found.");
        }
        return "redirect:/admin/bookings";
    }
}