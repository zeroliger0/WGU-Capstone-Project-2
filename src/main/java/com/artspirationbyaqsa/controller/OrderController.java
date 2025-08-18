package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Order;
import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.service.OrderService;
import com.artspirationbyaqsa.service.ProductService;
import com.artspirationbyaqsa.service.CartService;
import jakarta.servlet.http.HttpSession;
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
 * Updated to work with the new cart system
 */
@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;
    private final CartService cartService;

    @Autowired
    public OrderController(OrderService orderService, ProductService productService, CartService cartService) {
        this.orderService = orderService;
        this.productService = productService;
        this.cartService = cartService;
    }

    /**
     * Legacy direct order creation (for backward compatibility)
     * Redirects to cart-based flow
     */
    @GetMapping("/create/{productId}")
    public String createOrderForm(@PathVariable Long productId,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Optional<Product> product = productService.findById(productId);

        if (product.isEmpty() || !product.get().getIsAvailable()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Product is not available.");
            return "redirect:/products/gallery";
        }

        try {
            // Add product to cart and redirect to cart
            cartService.addToCart(session, productId, 1);
            redirectAttributes.addFlashAttribute("successMessage", "Product added to cart!");
            return "redirect:/cart";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error adding product to cart.");
            return "redirect:/products/gallery";
        }
    }

    /**
     * Legacy order submission (for any existing direct order forms)
     */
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

    /**
     * Order confirmation page (legacy and new)
     */
    @GetMapping("/confirmation")
    public String orderConfirmation(@RequestParam(required = false) Long orderId, Model model) {
        if (orderId != null) {
            orderService.findById(orderId).ifPresent(order ->
                    model.addAttribute("order", order));
        }
        model.addAttribute("pageTitle", "Order Confirmation - Artspiration by Aqsa");
        return "orders/confirmation";
    }

    /**
     * Quick buy endpoint (adds to cart and goes to checkout)
     */
    @PostMapping("/quick-buy")
    public String quickBuy(@RequestParam Long productId,
                           @RequestParam(defaultValue = "1") int quantity,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        try {
            // Add to cart
            cartService.addToCart(session, productId, quantity);

            // Redirect directly to checkout
            return "redirect:/checkout";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/products/gallery";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "There was an error processing your request. Please try again.");
            return "redirect:/products/gallery";
        }
    }
}