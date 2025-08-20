package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.HashMap;

/**
 * Payment processing service for vendor integration
 * Supports multiple payment methods as required by capstone project
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    @Value("${app.payment.stripe.public-key:}")
    private String stripePublicKey;

    @Value("${app.payment.paypal.client-id:}")
    private String paypalClientId;

    @Value("${app.payment.square.app-id:}")
    private String squareAppId;

    /**
     * Generate payment options for checkout
     */
    public Map<String, Object> generatePaymentOptions(Order order) {
        Map<String, Object> paymentOptions = new HashMap<>();

        // Stripe Payment Intent (for credit cards)
        if (!stripePublicKey.isEmpty()) {
            paymentOptions.put("stripe", createStripePaymentData(order));
        }

        // PayPal payment data
        if (!paypalClientId.isEmpty()) {
            paymentOptions.put("paypal", createPayPalPaymentData(order));
        }

        // Square payment data (good for small businesses)
        if (!squareAppId.isEmpty()) {
            paymentOptions.put("square", createSquarePaymentData(order));
        }

        // Manual payment options (for class project)
        paymentOptions.put("manual", createManualPaymentOptions(order));

        return paymentOptions;
    }

    private Map<String, Object> createStripePaymentData(Order order) {
        Map<String, Object> stripeData = new HashMap<>();
        stripeData.put("publicKey", stripePublicKey);
        stripeData.put("amount", order.getTotalAmount().multiply(new BigDecimal("100")).intValue()); // Stripe uses cents
        stripeData.put("currency", "usd");
        stripeData.put("description", "Artspiration by Aqsa - " + order.getProduct().getTitle());
        return stripeData;
    }

    private Map<String, Object> createPayPalPaymentData(Order order) {
        Map<String, Object> paypalData = new HashMap<>();
        paypalData.put("clientId", paypalClientId);
        paypalData.put("amount", order.getTotalAmount().toString());
        paypalData.put("currency", "USD");
        paypalData.put("description", "Custom Artwork Purchase");
        return paypalData;
    }

    private Map<String, Object> createSquarePaymentData(Order order) {
        Map<String, Object> squareData = new HashMap<>();
        squareData.put("appId", squareAppId);
        squareData.put("amount", order.getTotalAmount().multiply(new BigDecimal("100")).intValue());
        squareData.put("currency", "USD");
        return squareData;
    }

    private Map<String, Object> createManualPaymentOptions(Order order) {
        Map<String, Object> manualOptions = new HashMap<>();
        manualOptions.put("venmo", "@AqsaArt");
        manualOptions.put("zelle", "artspirationbyaqsa@gmail.com");
        manualOptions.put("cashapp", "$AqsaArt");
        manualOptions.put("bankTransfer", true);
        manualOptions.put("localPickupCash", true);
        manualOptions.put("amount", order.getTotalAmount());
        manualOptions.put("orderId", order.getId());
        return manualOptions;
    }

    /**
     * Process payment confirmation
     */
    public boolean processPaymentConfirmation(String paymentMethod, String transactionId, Long orderId) {
        log.info("Processing payment confirmation: method={}, transactionId={}, orderId={}",
                paymentMethod, transactionId, orderId);

        // In a real system, you'd verify the payment with the vendor
        // For the capstone project, we'll simulate successful processing

        switch (paymentMethod.toLowerCase()) {
            case "stripe":
                return processStripePayment(transactionId, orderId);
            case "paypal":
                return processPayPalPayment(transactionId, orderId);
            case "square":
                return processSquarePayment(transactionId, orderId);
            case "manual":
                return processManualPayment(transactionId, orderId);
            default:
                log.warn("Unknown payment method: {}", paymentMethod);
                return false;
        }
    }

    private boolean processStripePayment(String paymentIntentId, Long orderId) {
        // Simulate Stripe payment verification
        log.info("Simulating Stripe payment verification for payment intent: {}", paymentIntentId);
        return true; // In real implementation, verify with Stripe API
    }

    private boolean processPayPalPayment(String paymentId, Long orderId) {
        // Simulate PayPal payment verification
        log.info("Simulating PayPal payment verification for payment: {}", paymentId);
        return true; // In real implementation, verify with PayPal API
    }

    private boolean processSquarePayment(String paymentId, Long orderId) {
        // Simulate Square payment verification
        log.info("Simulating Square payment verification for payment: {}", paymentId);
        return true; // In real implementation, verify with Square API
    }

    private boolean processManualPayment(String reference, Long orderId) {
        // Manual payments require admin verification
        log.info("Manual payment submitted with reference: {} for order: {}", reference, orderId);
        return true; // Manual payments are marked as pending until admin confirms
    }

    /**
     * Get available payment methods
     */
    public Map<String, Boolean> getAvailablePaymentMethods() {
        Map<String, Boolean> methods = new HashMap<>();
        methods.put("stripe", !stripePublicKey.isEmpty());
        methods.put("paypal", !paypalClientId.isEmpty());
        methods.put("square", !squareAppId.isEmpty());
        methods.put("manual", true); // Always available
        return methods;
    }
}