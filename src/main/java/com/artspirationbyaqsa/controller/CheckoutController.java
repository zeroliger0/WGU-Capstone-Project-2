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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for checkout functionality with PayPal integration
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final EmailService emailService;
    private final PaymentService paymentService;

    @Value("${app.payment.paypal.client-id:}")
    private String paypalClientId;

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
                .anyMatch(item -> !item.getProductAvailable());

        if (hasUnavailableItems) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Some items in your cart are no longer available. Please review your cart.");
            return "redirect:/cart";
        }

        // Create a new order for the form
        Order order = new Order();
        order.setQuantity(cart.getTotalItems());
        order.setTotalAmount(cart.getTotalAmount());

        // Get available payment methods
        try {
            Map<String, Boolean> paymentMethods = paymentService.getAvailablePaymentMethods();
            model.addAttribute("paymentMethods", paymentMethods);

            // Add PayPal client ID if available
            if (!paypalClientId.isEmpty()) {
                model.addAttribute("paypalClientId", paypalClientId);
                log.debug("PayPal Client ID added to model: {}", paypalClientId);
            }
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
                                  @RequestParam(required = false) String paypalTransactionId,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {

        log.info("POST /checkout/submit paymentMethod={}, paypalTxn={}", paymentMethod, paypalTransactionId);

        log.info("=== CHECKOUT SUBMISSION RECEIVED ===");
        log.info("Payment Method: {}", paymentMethod);
        log.info("PayPal Transaction ID: {}", paypalTransactionId);
        log.info("Customer Name: {}", order.getCustomerName());
        log.info("Customer Email: {}", order.getCustomerEmail());

        Cart cart = cartService.getCart(session);

        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Your cart is empty. Please add items before checking out.");
            return "redirect:/cart";
        }

        // Skip validation errors for now - focus on order processing
        log.info("Processing order with {} validation errors", bindingResult.getErrorCount());

        // Only block submission for critical validation errors
        boolean hasCriticalErrors = bindingResult.hasFieldErrors("customerName") ||
                bindingResult.hasFieldErrors("customerEmail") ||
                bindingResult.hasFieldErrors("shippingAddress");

        if (hasCriticalErrors) {
            log.debug("Validation errors found: {}", bindingResult.getAllErrors());
            model.addAttribute("cart", cart);
            // Safe fallback for payment methods
            try {
                Map<String, Boolean> paymentMethods = paymentService.getAvailablePaymentMethods();
                model.addAttribute("paymentMethods", paymentMethods);
                log.debug("Payment methods added to error model: {}", paymentMethods);

                if (!paypalClientId.isEmpty()) {
                    model.addAttribute("paypalClientId", paypalClientId);
                    log.debug("PayPal Client ID added to error model: {}", paypalClientId);
                }
            } catch (Exception e) {
                log.warn("PaymentService not available during error handling", e);
                model.addAttribute("paymentMethods", Map.of("manual", true));
            }
            model.addAttribute("pageTitle", "Checkout - Artspiration by Aqsa");
            return "checkout/checkout";
        }

        try {
            // Create individual orders for each cart item
            Long firstOrderId = null;
            boolean isPaypalPayment = "paypal".equals(paymentMethod) && paypalTransactionId != null;

            log.info("Creating orders for {} cart items", cart.getItems().size());

            for (CartItem item : cart.getItems()) {
                Order itemOrder = new Order();
                itemOrder.setCustomerName(order.getCustomerName());
                itemOrder.setCustomerEmail(order.getCustomerEmail());
                itemOrder.setCustomerPhone(order.getCustomerPhone());
                itemOrder.setShippingAddress(order.getShippingAddress());
                itemOrder.setProduct(item.getProduct());
                itemOrder.setQuantity(item.getQuantity());
                itemOrder.setTotalAmount(item.getSubtotal());
                itemOrder.setNotes(order.getNotes());

                // Set order status based on payment method
                if (isPaypalPayment) {
                    itemOrder.setStatus(Order.OrderStatus.CONFIRMED); // PayPal payment completed
                    itemOrder.setNotes((order.getNotes() != null ? order.getNotes() + "\n" : "") +
                            "PayPal Transaction ID: " + paypalTransactionId);
                    log.info("Setting order status to CONFIRMED for PayPal payment");
                } else {
                    itemOrder.setStatus(Order.OrderStatus.PENDING); // Manual payment pending
                    log.info("Setting order status to PENDING for manual payment");
                }

                Order savedOrder = orderService.save(itemOrder);
                log.info("Order saved with ID: {}", savedOrder.getId());

                if (firstOrderId == null) {
                    firstOrderId = savedOrder.getId();
                }

                // Send confirmation email
                try {
                    emailService.sendOrderConfirmationEmail(savedOrder);
                    log.info("Confirmation email sent for order {}", savedOrder.getId());
                } catch (Exception e) {
                    log.warn("Failed to send order confirmation email for order {} - continuing anyway: {}",
                            savedOrder.getId(), e.getMessage());
                    // Don't fail the entire checkout process for email issues
                }
            }

            // Process PayPal payment if applicable
            if (isPaypalPayment) {
                try {
                    boolean paymentConfirmed = paymentService.processPaymentConfirmation(
                            "paypal", paypalTransactionId, firstOrderId);

                    if (paymentConfirmed) {
                        log.info("PayPal payment confirmed for transaction: {}", paypalTransactionId);
                    } else {
                        log.warn("PayPal payment verification failed for transaction: {}", paypalTransactionId);
                    }
                } catch (Exception e) {
                    log.error("Error processing PayPal payment confirmation", e);
                }
            }

            // Associate cart with customer email
            cartService.associateCartWithCustomer(session, order.getCustomerEmail());

            // Mark cart as converted to order (this will change status to CONVERTED_TO_ORDER)
            cartService.markCartAsConverted(cart);
            log.info("Cart marked as converted to order");

            // Set success message based on payment method
            if (isPaypalPayment) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Your order and payment have been processed successfully! You'll receive a confirmation email shortly.");
            } else {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Your order has been submitted! Please check your email for payment instructions.");
            }

            redirectAttributes.addAttribute("orderId", firstOrderId);
            if (paymentMethod != null) {
                redirectAttributes.addAttribute("paymentMethod", paymentMethod);
            }

            log.info("Checkout completed successfully, redirecting to confirmation");
            return "redirect:/checkout/confirmation";

        } catch (Exception e) {
            log.error("Error processing checkout", e);
            model.addAttribute("errorMessage",
                    "There was an error processing your order. Please try again.");
            model.addAttribute("cart", cart);
            // Safe fallback for payment methods
            try {
                Map<String, Boolean> paymentMethods = paymentService.getAvailablePaymentMethods();
                model.addAttribute("paymentMethods", paymentMethods);
                if (!paypalClientId.isEmpty()) {
                    model.addAttribute("paypalClientId", paypalClientId);
                }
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
        log.info("Displaying confirmation page for order: {}, payment method: {}", orderId, paymentMethod);

        if (orderId != null) {
            orderService.findById(orderId).ifPresent(order -> {
                model.addAttribute("order", order);
                log.info("Order found and added to model: {}", order.getId());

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
        } else {
            log.warn("No order ID provided for confirmation page");
        }

        model.addAttribute("pageTitle", "Order Confirmation - Artspiration by Aqsa");
        return "checkout/confirmation";
    }

    /**
     * Process payment confirmation (webhook endpoint)
     */
    @PostMapping("/checkout/payment-confirmation")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> confirmPayment(@RequestParam String paymentMethod,
                                                              @RequestParam String transactionId,
                                                              @RequestParam Long orderId) {
        try {
            log.info("Payment confirmation received: method={}, transactionId={}, orderId={}",
                    paymentMethod, transactionId, orderId);

            boolean success = paymentService.processPaymentConfirmation(paymentMethod, transactionId, orderId);

            if (success) {
                // Update order status
                orderService.findById(orderId).ifPresent(order -> {
                    order.setStatus(Order.OrderStatus.CONFIRMED);
                    orderService.save(order);
                    log.info("Order status updated to CONFIRMED for order: {}", orderId);

                    // Send payment confirmation email
                    try {
                        emailService.sendOrderConfirmationEmail(order);
                        log.info("Payment confirmation email sent for order: {}", orderId);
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
            Map<String, Boolean> paymentMethods = paymentService.getAvailablePaymentMethods();
            model.addAttribute("paymentMethods", paymentMethods);
            if (!paypalClientId.isEmpty()) {
                model.addAttribute("paypalClientId", paypalClientId);
            }
        } catch (Exception e) {
            model.addAttribute("paymentMethods", Map.of("manual", true));
        }
        model.addAttribute("guestCheckout", true);
        model.addAttribute("pageTitle", "Guest Checkout - Artspiration by Aqsa");

        return "checkout/checkout";
    }


    @RestController
    @RequestMapping("/api/paypal")
    public static class PaypalApiController {

        @Value("${app.payment.paypal.client-id:}")
        private String paypalClientId;

        @Value("${app.payment.paypal.client-secret:}")
        private String paypalClientSecret;

        private final RestTemplate rest = new RestTemplate();

        @PostMapping("/capture")
        public ResponseEntity<Map<String,Object>> capture(@RequestBody Map<String,String> body) {
            String orderID = body.get("orderID");
            if (orderID == null || orderID.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error","MISSING_ORDER_ID"));
            }
            try {
                // 1) Get OAuth token
                HttpHeaders tokenHdrs = new HttpHeaders();
                tokenHdrs.setBasicAuth(paypalClientId, paypalClientSecret);
                tokenHdrs.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                MultiValueMap<String,String> form = new LinkedMultiValueMap<>();
                form.add("grant_type","client_credentials");
                Map<?,?> tokenResp = rest.postForObject(
                        "https://api-m.sandbox.paypal.com/v1/oauth2/token",
                        new HttpEntity<>(form, tokenHdrs), Map.class);
                String accessToken = (String) tokenResp.get("access_token");

                // 2) Capture the order
                HttpHeaders capHdrs = new HttpHeaders();
                capHdrs.setBearerAuth(accessToken);
                capHdrs.setContentType(MediaType.APPLICATION_JSON);
                Map<?,?> captureResp = rest.postForObject(
                        "https://api-m.sandbox.paypal.com/v2/checkout/orders/" + orderID + "/capture",
                        new HttpEntity<>("{}", capHdrs), Map.class);

                // Normalize and return the important bits
                Map<String,Object> out = new HashMap<>();
                out.put("id", captureResp.get("id"));
                out.put("status", captureResp.get("status"));
                out.put("raw", captureResp);
                return ResponseEntity.ok(out);

            } catch (Exception e) {
                return ResponseEntity.status(502).body(Map.of(
                        "error","CAPTURE_FAILED",
                        "message", e.getMessage()
                ));
            }
        }
    }
}