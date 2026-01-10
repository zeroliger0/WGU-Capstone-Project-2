package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Booking controller for event booking functionality
 */
@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    @Autowired
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/events")
    public String eventsPage(Model model) {
        model.addAttribute("bookingRequest", new BookingRequest());
        model.addAttribute("serviceTypes", BookingRequest.ServiceType.values());
        model.addAttribute("occasions", BookingRequest.Occasion.values());
        model.addAttribute("pageTitle", "Book Your Event - Artspiration by Aqsa");
        return "bookings/events";
    }

    @PostMapping("/submit")
    public String submitBooking(@Valid @ModelAttribute BookingRequest bookingRequest,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("serviceTypes", BookingRequest.ServiceType.values());
            model.addAttribute("occasions", BookingRequest.Occasion.values());
            model.addAttribute("pageTitle", "Book Your Event - Artspiration by Aqsa");
            return "bookings/events";
        }

        try {
            // Set default status and calculate estimated price
            bookingRequest.setStatus(BookingRequest.BookingStatus.PENDING);
            bookingRequest.setEstimatedPrice(bookingRequest.calculateEstimatedPrice());

            BookingRequest savedBooking = bookingService.save(bookingRequest);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your booking request has been submitted successfully! We'll contact you within 24 hours.");
            redirectAttributes.addAttribute("bookingId", savedBooking.getId());

            return "redirect:/bookings/confirmation";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "There was an error submitting your booking. Please try again.");
            model.addAttribute("serviceTypes", BookingRequest.ServiceType.values());
            model.addAttribute("occasions", BookingRequest.Occasion.values());
            model.addAttribute("pageTitle", "Book Your Event - Artspiration by Aqsa");
            return "bookings/events";
        }
    }

    @GetMapping("/confirmation")
    public String bookingConfirmation(@RequestParam(required = false) Long bookingId, Model model) {
        if (bookingId != null) {
            bookingService.findById(bookingId).ifPresent(booking ->
                    model.addAttribute("booking", booking));
        }
        model.addAttribute("pageTitle", "Booking Confirmation - Artspiration by Aqsa");
        return "bookings/confirmation";
    }
}