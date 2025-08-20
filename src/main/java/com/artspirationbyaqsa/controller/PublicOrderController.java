package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Order;
import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.repository.OrderRepository;
import com.artspirationbyaqsa.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class PublicOrderController {

    private final OrderRepository orderRepository;

    // Only needed if Order.product is NOT NULL in DB schema
    private final ProductRepository productRepository;

    //@GetMapping("/custom-request")
    public String showCustomRequestPage() {
        // Renders src/main/resources/templates/custom-request.html
        return "custom-request";
    }

    @GetMapping("/custom-request/thanks")
    public String showCustomRequestThanks() {
        return "custom-request-thanks"; // resolves templates/custom-request-thanks.html
    }

    @PostMapping("/orders/custom")
    public String createCustomOrder(@RequestParam String customerName,
                                    @RequestParam String customerEmail,
                                    @RequestParam String customerPhone,
                                    @RequestParam String location,
                                    @RequestParam(required=false) BigDecimal estimatedPrice,
                                    @RequestParam String eventType,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDate,
                                    @RequestParam int guestCount,
                                    @RequestParam(required=false) String specialRequests,
                                    RedirectAttributes ra) {

        // ... build and save the Order exactly as you do today ...
        Order o = new Order();
        o.setCustomerName(customerName);
        o.setCustomerEmail(customerEmail);
        o.setCustomerPhone(customerPhone);
        o.setShippingAddress(location);
        o.setQuantity(1);
        o.setTotalAmount(estimatedPrice != null ? estimatedPrice : BigDecimal.ZERO);
        o.setStatus(Order.OrderStatus.PENDING);
        o.setNotes(String.format(
                "CUSTOM COMMISSION — type: %s, date: %s, guests: %d, notes: %s",
                eventType, eventDate, guestCount, specialRequests
        ));

        // If you attach a “Custom Commission” product, do that here (as you do now)
        // and remember to call p.setIsAvailable(false) if needed.

        // 1) Reuse or create the singleton "Custom Commission" Product
        Product commission = productRepository.findByTitleIgnoreCase("Custom Commission")
                .orElseGet(() -> {
                    Product p = new Product();
                    p.setTitle("Custom Commission");
                    p.setCategory(Product.ProductCategory.CUSTOM);             // REQUIRED
                    p.setDescription("Placeholder for custom commission orders"); // REQUIRED (@NotBlank)
                    p.setPrice(new BigDecimal("0.01"));                        // > 0 to satisfy validation
                    p.setImageUrl("/images/custom-commission.png");            // any non-blank URL
                    p.setIsAvailable(false);                                   // keep it out of catalog
                    return productRepository.save(p);
                });

        boolean dirty = false;
        if (commission.getCategory() == null) {
            commission.setCategory(Product.ProductCategory.CUSTOM); dirty = true;
        }
        if (commission.getDescription() == null || commission.getDescription().isBlank()) {
            commission.setDescription("Placeholder for custom commission orders"); dirty = true;
        }
        if (commission.getPrice() == null || commission.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            commission.setPrice(new BigDecimal("0.01")); dirty = true;
        }
        if (commission.getImageUrl() == null || commission.getImageUrl().isBlank()) {
            commission.setImageUrl("/images/custom-commission.png"); dirty = true;
        }
        if (Boolean.TRUE.equals(commission.getIsAvailable())) {
            commission.setIsAvailable(false); dirty = true;
        }
        if (dirty) {
            commission = productRepository.save(commission);
        }

// 2) Attach it to the order before saving
        o.setProduct(commission);
        Order saved = orderRepository.save(o);

        ra.addFlashAttribute("orderId", saved.getId());
        ra.addFlashAttribute("customerName", saved.getCustomerName());
        ra.addFlashAttribute("message",
                "Thanks! I received your request and will reply within 24–48 hours.");

        return "redirect:/custom-request/thanks";
    }
}
