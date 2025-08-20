package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Cart;
import com.artspirationbyaqsa.service.CartService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/**
 * Controller for shopping cart functionality
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class CartController {

    private final CartService cartService;

    /**
     * Display cart page
     */
    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        log.info("=== CART VIEW REQUEST ===");
        log.info("Session ID: {}", session.getId());

        try {
            Cart cart = cartService.getCart(session);
            log.info("Cart loaded: ID={}, Items={}, Total=${}",
                    cart.getId(), cart.getTotalItems(), cart.getTotalAmount());

            model.addAttribute("cart", cart);
            model.addAttribute("pageTitle", "Shopping Cart - Artspiration by Aqsa");

            log.info("Cart view successful - returning cart/view template");
            return "cart/view";
        } catch (Exception e) {
            log.error("=== CART VIEW ERROR ===", e);
            log.error("Session ID: {}", session.getId());
            log.error("Error type: {}", e.getClass().getSimpleName());
            log.error("Error message: {}", e.getMessage());

            // Return to gallery with error message instead of error page
            model.addAttribute("errorMessage", "There was an error loading your cart: " + e.getMessage());
            return "redirect:/products/gallery";
        }
    }

    /**
     * Add product to cart via POST
     */
    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        try {
            Cart cart = cartService.addToCart(session, productId, quantity);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Product added to cart successfully!");
            log.info("Added product {} to cart for session {}", productId, session.getId());
            return "redirect:/cart";
        } catch (IllegalArgumentException e) {
            log.warn("Invalid add to cart request: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/products/gallery";
        } catch (Exception e) {
            log.error("Error adding product {} to cart for session {}", productId, session.getId(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "There was an error adding the product to your cart. Please try again.");
            return "redirect:/products/gallery";
        }
    }

    /**
     * Add product to cart via AJAX - Fixed to handle constraint violations gracefully
     */
    @PostMapping("/cart/add-ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCartAjax(@RequestParam Long productId,
                                                             @RequestParam(defaultValue = "1") int quantity,
                                                             HttpSession session) {
        try {
            Cart cart = cartService.addToCart(session, productId, quantity);
            log.info("Added product {} to cart via AJAX for session {}", productId, session.getId());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Product added to cart!",
                    "cartItemCount", cart.getTotalItems(),
                    "cartTotal", cart.getTotalAmount()
            ));
        } catch (IllegalArgumentException e) {
            log.warn("Invalid AJAX add to cart request: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // Handle constraint violations gracefully - check if item was actually added
            log.info("Constraint violation in AJAX request - checking if product was added by concurrent request");
            try {
                Cart currentCart = cartService.getCart(session);
                int currentQuantity = currentCart.getProductQuantity(productId);

                if (currentQuantity > 0) {
                    log.info("Product {} was already added by concurrent request, returning success", productId);
                    return ResponseEntity.ok(Map.of(
                            "success", true,
                            "message", "Product added to cart!",
                            "cartItemCount", currentCart.getTotalItems(),
                            "cartTotal", currentCart.getTotalAmount()
                    ));
                } else {
                    log.warn("Constraint violation and product not in cart - genuine error");
                    return ResponseEntity.internalServerError().body(Map.of(
                            "success", false,
                            "message", "There was an error adding the product to your cart."
                    ));
                }
            } catch (Exception ex) {
                log.error("Error checking cart state after constraint violation", ex);
                return ResponseEntity.internalServerError().body(Map.of(
                        "success", false,
                        "message", "There was an error adding the product to your cart."
                ));
            }
        } catch (Exception e) {
            log.error("Error adding product {} to cart via AJAX for session {}", productId, session.getId(), e);

            // Check if it's a race condition where the item was actually added
            try {
                Cart currentCart = cartService.getCart(session);
                int currentQuantity = currentCart.getProductQuantity(productId);

                if (currentQuantity > 0) {
                    log.info("Error occurred but product {} is in cart, treating as success", productId);
                    return ResponseEntity.ok(Map.of(
                            "success", true,
                            "message", "Product added to cart!",
                            "cartItemCount", currentCart.getTotalItems(),
                            "cartTotal", currentCart.getTotalAmount()
                    ));
                }
            } catch (Exception ex) {
                log.warn("Could not check cart state after error: {}", ex.getMessage());
            }

            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "There was an error adding the product to your cart."
            ));
        }
    }

    /**
     * Update cart item quantity
     */
    @PostMapping("/cart/update")
    public String updateCartItem(@RequestParam Long productId,
                                 @RequestParam int quantity,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            cartService.updateCartItemQuantity(session, productId, quantity);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Cart updated successfully!");
            log.debug("Updated cart item {} quantity to {} for session {}", productId, quantity, session.getId());
        } catch (Exception e) {
            log.error("Error updating cart item {} for session {}", productId, session.getId(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "There was an error updating your cart. Please try again.");
        }
        return "redirect:/cart";
    }

    /**
     * Update cart item quantity via AJAX
     */
    @PostMapping("/cart/update-ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateCartItemAjax(@RequestParam Long productId,
                                                                  @RequestParam int quantity,
                                                                  HttpSession session) {
        try {
            Cart cart = cartService.updateCartItemQuantity(session, productId, quantity);
            log.debug("Updated cart item {} quantity to {} via AJAX for session {}", productId, quantity, session.getId());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Cart updated!",
                    "cartItemCount", cart.getTotalItems(),
                    "cartTotal", cart.getTotalAmount()
            ));
        } catch (Exception e) {
            log.error("Error updating cart item {} via AJAX for session {}", productId, session.getId(), e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "Error updating cart item."
            ));
        }
    }

    /**
     * Remove product from cart
     */
    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long productId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            cartService.removeFromCart(session, productId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Product removed from cart!");
            log.debug("Removed product {} from cart for session {}", productId, session.getId());
        } catch (Exception e) {
            log.error("Error removing product {} from cart for session {}", productId, session.getId(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "There was an error removing the product from your cart.");
        }
        return "redirect:/cart";
    }

    /**
     * Remove product from cart via AJAX
     */
    @PostMapping("/cart/remove-ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeFromCartAjax(@RequestParam Long productId,
                                                                  HttpSession session) {
        try {
            Cart cart = cartService.removeFromCart(session, productId);
            log.debug("Removed product {} from cart via AJAX for session {}", productId, session.getId());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Product removed from cart!",
                    "cartItemCount", cart.getTotalItems(),
                    "cartTotal", cart.getTotalAmount()
            ));
        } catch (Exception e) {
            log.error("Error removing product {} from cart via AJAX for session {}", productId, session.getId(), e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "Error removing product from cart."
            ));
        }
    }

    /**
     * Clear entire cart
     */
    @PostMapping("/cart/clear")
    public String clearCart(HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            cartService.clearCart(session);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Cart cleared successfully!");
            log.debug("Cleared cart for session {}", session.getId());
        } catch (Exception e) {
            log.error("Error clearing cart for session {}", session.getId(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "There was an error clearing your cart.");
        }
        return "redirect:/cart";
    }

    /**
     * Get cart item count for navigation display
     */
    @GetMapping("/cart/count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCartCount(HttpSession session) {
        try {
            int count = cartService.getCartItemCount(session);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "count", count
            ));
        } catch (Exception e) {
            log.error("Error getting cart count for session {}", session.getId(), e);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "count", 0
            ));
        }
    }
}