package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Order;
import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.service.OrderService;
import com.artspirationbyaqsa.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Optional;

/**
 * Order controller for purchase functionality
 */
@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;

    @Autowired
    public OrderController(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
    }

    @GetMapping("/create/{productId}")
    public String createOrderForm(@PathVariable Long productId, Model model) {
        Optional<Product> product = productService.findById(productId);

        if (product.isEmpty() || !product.get().getIsAvailable()) {
            return "redirect:/products/gallery";
        }

        Order order = new Order();
        order.setProduct(product.get());
        order.setQuantity(1);
        order.calculateTotalAmount(); // Explicitly calculate after setting both product and quantity

        model.addAttribute("order", order);
        model.addAttribute("product", product.get());
        model.addAttribute("pageTitle", "Order " + product.get().getTitle() + " - Artspiration by Aqsa");

        return "orders/create";
    }

    @PostMapping("/submit")
    public String submitOrder(@Valid @ModelAttribute Order order,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        // Validate product exists and is available
        if (order.getProduct() == null || order.getProduct().getId() == null) {
            bindingResult.rejectValue("product", "error.product", "Product is required");
        } else {
            Optional<Product> product = productService.findById(order.getProduct().getId());
            if (product.isEmpty() || !product.get().getIsAvailable()) {
                bindingResult.rejectValue("product", "error.product", "Product is not available");
            } else {
                order.setProduct(product.get());
                order.calculateTotalAmount(); // Calculate after setting the product
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("product", order.getProduct());
            model.addAttribute("pageTitle", "Order Form - Artspiration by Aqsa");
            return "orders/create";
        }

        try {
            // Set default status and ensure total is calculated
            order.setStatus(Order.OrderStatus.PENDING);
            order.calculateTotalAmount(); // Final calculation before saving

            Order savedOrder = orderService.save(order);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your order has been submitted successfully! We'll contact you within 24 hours to confirm details and arrange payment.");
            redirectAttributes.addAttribute("orderId", savedOrder.getId());

            return "redirect:/orders/confirmation";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "There was an error submitting your order. Please try again.");
            model.addAttribute("product", order.getProduct());
            model.addAttribute("pageTitle", "Order Form - Artspiration by Aqsa");
            return "orders/create";
        }
    }

    @GetMapping("/confirmation")
    public String orderConfirmation(@RequestParam(required = false) Long orderId, Model model) {
        if (orderId != null) {
            orderService.findById(orderId).ifPresent(order ->
                    model.addAttribute("order", order));
        }
        model.addAttribute("pageTitle", "Order Confirmation - Artspiration by Aqsa");
        return "orders/confirmation";
    }
}