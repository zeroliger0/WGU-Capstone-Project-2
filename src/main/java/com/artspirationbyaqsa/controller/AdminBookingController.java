package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/bookings")
@RequiredArgsConstructor
public class AdminBookingController {

    private final BookingService bookingService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Bookings");
        model.addAttribute("bookings", bookingService.findAll());
        return "admin/bookings";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        BookingRequest booking = bookingService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("booking", booking);
        return "admin/booking-detail"; // <-- must include "admin/"
    }

    @GetMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, RedirectAttributes ra) {
        bookingService.confirm(id);
        ra.addFlashAttribute("successMessage", "Booking confirmed.");
        return "redirect:/admin/bookings";
    }

    @GetMapping("/delete/{id}") // matches your link
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        bookingService.deleteById(id);
        ra.addFlashAttribute("successMessage", "Booking deleted.");
        return "redirect:/admin/bookings";
    }

    @PostMapping("/{id}/confirm")
    public String confirmPost(@PathVariable Long id, RedirectAttributes ra) {
        bookingService.confirm(id);
        ra.addFlashAttribute("successMessage", "Booking confirmed.");
        return "redirect:/admin/bookings/{id}";
    }

    @PostMapping("/{id}/delete")
    public String deletePost(@PathVariable Long id, RedirectAttributes ra) {
        bookingService.delete(id);
        ra.addFlashAttribute("successMessage", "Booking deleted.");
        return "redirect:/admin/bookings";
    }
}