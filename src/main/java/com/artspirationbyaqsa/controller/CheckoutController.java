package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Cart;
import com.artspirationbyaqsa.model.Order;
import com.artspirationbyaqsa.model.CartItem;
import com.artspirationbyaqsa.service.CartService;
import com.artspirationbyaqsa.service.OrderService;
import com.artspirationbyaqsa.service.EmailService;
import com.artspirationbyaqsa.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/**
 * Controller for checkout functionality with payment processing
 * FIXED: Email service method calls
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final EmailService emailService;
    private final PaymentService paymentService;

    /**
     * Display checkout page with payment options
     */
    @GetMapping("/checkout")
    public String showCheckout(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getCart(session);

        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Your cart is empty. Please add items before checking out.");
            return "redirect:/cart";
        }

        // Check if all items are still available
        boolean hasUnavailableItems = cart.getItems().stream()
                .anyMatch(item -> !item.isProductAvailable());

        if (hasUnavailableItems) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Some items in your cart are no longer available. Please review your cart.");
            return "redirect:/cart";
        }

        // Create a new order for the form
        Order order = new Order();
        order.setQuantity(cart.getTotalItems());
        order.setTotalAmount(cart.getTotalAmount());

        // Get available payment methods (if PaymentService exists)
        try {
            Map<String, Boolean> paymentMethods = paymentService.getAvailablePaymentMethods();
            model.addAttribute("paymentMethods", paymentMethods);
        } catch (Exception e) {
            log.debug("PaymentService not available, using default payment options");
            // Provide default payment options
            model.addAttribute("paymentMethods", Map.of("manual", true));
        }

        model.addAttribute("cart", cart);
        model.addAttribute("order", order);
        model.addAttribute("pageTitle", "Checkout - Artspiration by Aqsa");

        return "checkout/checkout";
    }

    /**
     * Process checkout form submission
     */
    @PostMapping("/checkout/submit")
    public String processCheckout(@Valid @ModelAttribute Order order,
                                  BindingResult bindingResult,
                                  @RequestParam(required = false) String paymentMethod,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {

        Cart cart = cartService.getCart(session);

        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Your cart is empty. Please add items before checking out.");
            return "redirect:/cart";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cart);
            // Safe fallback for payment methods
            try {
                model.addAttribute("paymentMethods", paymentService.getAvailablePaymentMethods());
            } catch (Exception e) {
                model.addAttribute("paymentMethods", Map.of("manual", true));
            }
            model.addAttribute("pageTitle", "Checkout - Artspiration by Aqsa");
            return "checkout/checkout";
        }

        try {
            // Create individual orders for each cart item
            Long firstOrderId = null;

            for (CartItem item : cart.getItems()) {
                Order itemOrder = new Order();
                itemOrder.setCustomerName(order.getCustomerName());
                itemOrder.setCustomerEmail(order.getCustomerEmail());
                itemOrder.setCustomerPhone(order.getCustomerPhone());
                itemOrder.setShippingAddress(order.getShippingAddress());
                itemOrder.setProduct(item.getProduct());
                itemOrder.setQuantity(item.getQuantity());
                itemOrder.setTotalAmount(item.getSubtotal());
                itemOrder.setStatus(Order.OrderStatus.PENDING);
                itemOrder.setNotes(order.getNotes());

                Order savedOrder = orderService.save(itemOrder);

                if (firstOrderId == null) {
                    firstOrderId = savedOrder.getId();
                }

                // FIXED: Send confirmation email with correct method signature
                try {
                    emailService.sendOrderConfirmationEmail(savedOrder);
                } catch (Exception e) {
                    log.error("Failed to send order confirmation email for order {}", savedOrder.getId(), e);
                    // Don't fail the entire checkout process for email issues
                }
            }

            // Associate cart with customer email
            cartService.associateCartWithCustomer(session, order.getCustomerEmail());

            // Mark cart as converted to order
            cartService.markCartAsConverted(cart);

            // Handle payment method selection
            if ("manual".equals(paymentMethod)) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Your order has been submitted! Please check your email for payment instructions.");
            } else {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Your order has been submitted successfully! We'll contact you within 24 hours to confirm details and arrange payment.");
            }

            redirectAttributes.addAttribute("orderId", firstOrderId);
            if (paymentMethod != null) {
                redirectAttributes.addAttribute("paymentMethod", paymentMethod);
            }

            return "redirect:/checkout/confirmation";

        } catch (Exception e) {
            log.error("Error processing checkout", e);
            model.addAttribute("errorMessage",
                    "There was an error processing your order. Please try again.");
            model.addAttribute("cart", cart);
            // Safe fallback for payment methods
            try {
                model.addAttribute("paymentMethods", paymentService.getAvailablePaymentMethods());
            } catch (Exception ex) {
                model.addAttribute("paymentMethods", Map.of("manual", true));
            }
            model.addAttribute("pageTitle", "Checkout - Artspiration by Aqsa");
            return "checkout/checkout";
        }
    }

    /**
     * Display checkout confirmation page with payment options
     */
    @GetMapping("/checkout/confirmation")
    public String checkoutConfirmation(@RequestParam(required = false) Long orderId,
                                       @RequestParam(required = false) String paymentMethod,
                                       Model model) {
        if (orderId != null) {
            orderService.findById(orderId).ifPresent(order -> {
                model.addAttribute("order", order);

                // Generate payment options if PaymentService is available and needed
                if (paymentMethod != null && !"manual".equals(paymentMethod)) {
                    try {
                        Map<String, Object> paymentOptions = paymentService.generatePaymentOptions(order);
                        model.addAttribute("paymentOptions", paymentOptions);
                        model.addAttribute("selectedPaymentMethod", paymentMethod);
                    } catch (Exception e) {
                        log.debug("PaymentService not available for payment options");
                    }
                }
            });
        }

        model.addAttribute("pageTitle", "Order Confirmation - Artspiration by Aqsa");
        return "checkout/confirmation";
    }

    /**
     * Process payment confirmation (webhook endpoint) - OPTIONAL
     * Only available if PaymentService is implemented
     */
    @PostMapping("/checkout/payment-confirmation")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> confirmPayment(@RequestParam String paymentMethod,
                                                              @RequestParam String transactionId,
                                                              @RequestParam Long orderId) {
        try {
            // Check if PaymentService is available
            boolean success = paymentService.processPaymentConfirmation(paymentMethod, transactionId, orderId);

            if (success) {
                // Update order status
                orderService.findById(orderId).ifPresent(order -> {
                    order.setStatus(Order.OrderStatus.CONFIRMED);
                    orderService.save(order);

                    // FIXED: Send payment confirmation email with correct method
                    try {
                        // For now, just send regular order confirmation
                        // If you want payment-specific email, add that method to EmailService
                        emailService.sendOrderConfirmationEmail(order);
                    } catch (Exception e) {
                        log.error("Failed to send payment confirmation email", e);
                    }
                });

                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Payment confirmed successfully"
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Payment verification failed"
                ));
            }
        } catch (Exception e) {
            log.error("Error confirming payment", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "Error processing payment confirmation"
            ));
        }
    }

    /**
     * Guest checkout (simplified version)
     */
    @GetMapping("/checkout/guest")
    public String guestCheckout(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getCart(session);

        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Your cart is empty. Please add items before checking out.");
            return "redirect:/cart";
        }

        Order order = new Order();
        order.setQuantity(cart.getTotalItems());
        order.setTotalAmount(cart.getTotalAmount());

        model.addAttribute("cart", cart);
        model.addAttribute("order", order);
        // Safe fallback for payment methods
        try {
            model.addAttribute("paymentMethods", paymentService.getAvailablePaymentMethods());
        } catch (Exception e) {
            model.addAttribute("paymentMethods", Map.of("manual", true));
        }
        model.addAttribute("guestCheckout", true);
        model.addAttribute("pageTitle", "Guest Checkout - Artspiration by Aqsa");

        return "checkout/checkout";
    }
}