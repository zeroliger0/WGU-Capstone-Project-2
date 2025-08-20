package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderRepository orderRepository;

    // DO NOT define a list() here. /admin/orders is already handled by AdminController.

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return orderRepository.findById(id)
                .map(order -> {
                    model.addAttribute("order", order);
                    return "admin/order-view";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("error", "Order not found.");
                    return "redirect:/admin/orders";
                });
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            ra.addFlashAttribute("success", "Order deleted.");
        } else {
            ra.addFlashAttribute("error", "Order not found.");
        }
        return "redirect:/admin/orders";
    }
}
