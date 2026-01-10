package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.CustomArtworkRequest;
import com.artspirationbyaqsa.service.CustomArtworkService;
import com.artspirationbyaqsa.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/custom-requests")
@RequiredArgsConstructor
public class AdminCustomArtController {

    private final CustomArtworkService customArtworkService;
    private final EmailService emailService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String query,
                       @RequestParam(required = false) CustomArtworkRequest.CustomRequestStatus status,
                       Model model) {

        Page<CustomArtworkRequest> requests = customArtworkService.searchRequests(
                query, status, PageRequest.of(page, size, Sort.by("createdAt").descending())
        );

        model.addAttribute("requests", requests);
        model.addAttribute("query", query);
        model.addAttribute("status", status);
        model.addAttribute("statuses", CustomArtworkRequest.CustomRequestStatus.values());
        model.addAttribute("pageTitle", "Manage Custom Art Requests - Admin");

        return "admin/custom-requests";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return customArtworkService.findById(id)
                .map(request -> {
                    model.addAttribute("request", request);
                    model.addAttribute("pageTitle", "Custom Art Request #" + id + " - Admin");
                    return "admin/custom-request-view";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("errorMessage", "Custom art request not found.");
                    return "redirect:/admin/custom-requests";
                });
    }

    @PostMapping("/{id}/accept")
    public String acceptRequest(@PathVariable Long id, RedirectAttributes ra) {
        try {
            CustomArtworkRequest request = customArtworkService.updateStatus(id, CustomArtworkRequest.CustomRequestStatus.ACCEPTED);
            emailService.sendCustomArtConfirmationEmail(request);
            ra.addFlashAttribute("successMessage",
                    "Custom art request accepted and confirmation email sent to " + request.getEmail());
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error accepting request: " + e.getMessage());
        }
        return "redirect:/admin/custom-requests/" + id;
    }

    @PostMapping("/{id}/quote")
    public String sendQuote(@PathVariable Long id,
                            @RequestParam String quoteDetails,
                            RedirectAttributes ra) {
        try {
            CustomArtworkRequest request = customArtworkService.updateStatus(id, CustomArtworkRequest.CustomRequestStatus.QUOTED);
            emailService.sendCustomArtQuoteEmail(request, quoteDetails);
            ra.addFlashAttribute("successMessage", "Quote sent to " + request.getEmail());
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error sending quote: " + e.getMessage());
        }
        return "redirect:/admin/custom-requests/" + id;
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam CustomArtworkRequest.CustomRequestStatus status,
                               RedirectAttributes ra) {
        try {
            customArtworkService.updateStatus(id, status);
            ra.addFlashAttribute("successMessage", "Status updated to " + status);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error updating status: " + e.getMessage());
        }
        return "redirect:/admin/custom-requests/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            customArtworkService.deleteById(id);
            ra.addFlashAttribute("successMessage", "Custom art request deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error deleting request: " + e.getMessage());
        }
        return "redirect:/admin/custom-requests";
    }
}