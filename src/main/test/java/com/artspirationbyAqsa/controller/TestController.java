package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.service.CartService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/**
 * Test controller for debugging routes and cart functionality
 * Remove this in production
 */
@Controller
@RequestMapping("/test")
@RequiredArgsConstructor
@Slf4j
public class TestController {

    private final CartService cartService;

    /**
     * Test cart session
     */
    @GetMapping("/cart-session")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testCartSession(HttpSession session) {
        try {
            var cart = cartService.getCart(session);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "sessionId", session.getId(),
                    "cartId", cart.getId() != null ? cart.getId() : "null",
                    "cartItems", cart.getTotalItems(),
                    "cartTotal", cart.getTotalAmount(),
                    "isEmpty", cart.isEmpty()
            ));
        } catch (Exception e) {
            log.error("Error testing cart session", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        }
    }

    /**
     * Test checkout availability
     */
    @GetMapping("/checkout-available")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testCheckoutAvailable() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "checkoutEndpoint", "/checkout",
                "message", "Checkout endpoint is available"
        ));
    }

    /**
     * Simple health check
     */
    @GetMapping("/health")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "timestamp", System.currentTimeMillis(),
                "service", "Artspiration by Aqsa"
        ));
    }
}