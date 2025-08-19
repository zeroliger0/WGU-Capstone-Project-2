package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.model.CustomArtworkRequest;
import com.artspirationbyaqsa.model.Order;
import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.service.*;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Admin controller for business management
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final ProductService productService;
    private final OrderService orderService;
    private final BookingService bookingService;
    private final ReportService reportService;
    private final CustomArtworkService customArtworkService;
    private final EmailService emailService;

    @Autowired
    public AdminController(ProductService productService, OrderService orderService,
                           BookingService bookingService, ReportService reportService,
                           CustomArtworkService customArtworkService, EmailService emailService) {
        this.productService = productService;
        this.orderService = orderService;
        this.bookingService = bookingService;
        this.reportService = reportService;
        this.customArtworkService = customArtworkService;
        this.emailService = emailService;
    }

    @GetMapping("")
    public String adminRoot() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Dashboard statistics
        model.addAttribute("totalProducts", productService.count());
        model.addAttribute("totalOrders", orderService.count());
        model.addAttribute("totalBookings", bookingService.count());
        model.addAttribute("totalCustomRequests", customArtworkService.count());
        model.addAttribute("pendingOrders", orderService.countByStatus(Order.OrderStatus.PENDING));
        model.addAttribute("pendingBookings", bookingService.countByStatus(BookingRequest.BookingStatus.PENDING));
        model.addAttribute("pendingCustomRequests", customArtworkService.countByStatus(CustomArtworkRequest.CustomRequestStatus.PENDING));

        // Recent orders and bookings
        Pageable recentPageable = PageRequest.of(0, 5, Sort.by("createdAt").descending());
        model.addAttribute("recentOrders", orderService.findAll(recentPageable).getContent());
        model.addAttribute("recentBookings", bookingService.findAll(recentPageable).getContent());
        model.addAttribute("recentCustomRequests", customArtworkService.findAll(recentPageable).getContent());

        model.addAttribute("pageTitle", "Admin Dashboard - Artspiration by Aqsa");
        return "admin/dashboard";
    }

    // Product Management
    //@GetMapping("/products")
    public String manageProducts(@RequestParam(defaultValue = "") String query,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Product> products = productService.search(query, pageable);

        model.addAttribute("products", products);
        model.addAttribute("query", query);
        model.addAttribute("pageTitle", "Manage Products - Admin");

        return "admin/products";
    }

    //@GetMapping("/products/add")
    public String addProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", Product.ProductCategory.values());
        model.addAttribute("pageTitle", "Add Product - Admin");
        return "admin/product-form";
    }

    //@GetMapping("/products/edit/{id}")
    public String editProductForm(@PathVariable Long id, Model model) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            model.addAttribute("product", product.get());
            model.addAttribute("categories", Product.ProductCategory.values());
            model.addAttribute("pageTitle", "Edit Product - Admin");
            return "admin/product-form";
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/save")
    public String saveProduct(@Valid @ModelAttribute Product product,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            // Log detailed binding/validation errors for troubleshooting
            log.warn("Validation errors while saving product. Payload: {}", product);
            bindingResult.getFieldErrors().forEach(error ->
                    log.warn("Field error - object: {}, field: {}, rejectedValue: {}, message: {}",
                            error.getObjectName(), error.getField(), error.getRejectedValue(), error.getDefaultMessage())
            );
            bindingResult.getGlobalErrors().forEach(error ->
                    log.warn("Global error - object: {}, message: {}", error.getObjectName(), error.getDefaultMessage())
            );

            model.addAttribute("categories", Product.ProductCategory.values());
            model.addAttribute("pageTitle", product.getId() == null ? "Add Product - Admin" : "Edit Product - Admin");
            return "admin/product-form";
        }

        try {
            productService.save(product);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Product " + (product.getId() == null ? "added" : "updated") + " successfully!");
            return "redirect:/admin/products";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error saving product: " + e.getMessage());
            model.addAttribute("categories", Product.ProductCategory.values());
            return "admin/product-form";
        }
    }

    //@PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Product deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting product: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }

    // Order Management
    @GetMapping("/orders")
    public String manageOrders(@RequestParam(defaultValue = "") String query,
                               @RequestParam(required = false) Order.OrderStatus status,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orders = orderService.searchOrders(query, null, null, status, pageable);

        model.addAttribute("orders", orders);
        model.addAttribute("query", query);
        model.addAttribute("status", status);
        model.addAttribute("statuses", Order.OrderStatus.values());
        model.addAttribute("pageTitle", "Manage Orders - Admin");

        return "admin/orders";
    }

    @PostMapping("/orders/update-status/{id}")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam Order.OrderStatus status,
                                    RedirectAttributes redirectAttributes) {
        try {
            orderService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Order status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating order status: " + e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    // Booking Management
    @GetMapping("/bookings/search")
    public String manageBookings(@RequestParam(defaultValue = "") String query,
                                 @RequestParam(required = false) BookingRequest.BookingStatus status,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("eventDate").ascending());
        Page<BookingRequest> bookings = bookingService.searchBookings(query, null, null, status, pageable);

        model.addAttribute("bookings", bookings);
        model.addAttribute("query", query);
        model.addAttribute("status", status);
        model.addAttribute("statuses", BookingRequest.BookingStatus.values());
        model.addAttribute("pageTitle", "Manage Bookings - Admin");

        return "admin/bookings";
    }

    @PostMapping("/bookings/update-status/{id}")
    public String updateBookingStatus(@PathVariable Long id,
                                      @RequestParam BookingRequest.BookingStatus status,
                                      RedirectAttributes redirectAttributes) {
        try {
            BookingRequest booking = bookingService.updateStatus(id, status);

            // Send confirmation email if status is CONFIRMED
            if (status == BookingRequest.BookingStatus.CONFIRMED) {
                emailService.sendBookingConfirmationEmail(booking);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Booking confirmed and confirmation email sent to " + booking.getCustomerEmail());
            } else {
                redirectAttributes.addFlashAttribute("successMessage", "Booking status updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating booking status: " + e.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    // Reports
    @GetMapping("/reports")
    public String reports(@RequestParam(required = false) String from,
                          @RequestParam(required = false) String to,
                          Model model) {
        // Get default date range (last 30 days)
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);

        // Override with provided dates if available
        if (from != null && !from.isEmpty()) {
            try {
                startDate = LocalDateTime.parse(from + "T00:00:00");
            } catch (Exception e) {
                log.warn("Invalid start date format: {}", from);
            }
        }

        if (to != null && !to.isEmpty()) {
            try {
                endDate = LocalDateTime.parse(to + "T23:59:59");
            } catch (Exception e) {
                log.warn("Invalid end date format: {}", to);
            }
        }

        // Get data for the default view
        model.addAttribute("orders", orderService.findByDateRange(startDate, endDate));
        model.addAttribute("bookings", bookingService.findByDateRange(startDate.toLocalDate(), endDate.toLocalDate()));
        model.addAttribute("from", from != null ? from : startDate.toLocalDate().toString());
        model.addAttribute("to", to != null ? to : endDate.toLocalDate().toString());
        model.addAttribute("pageTitle", "Reports - Admin");
        return "admin/reports";
    }

    @GetMapping("/reports/orders")
    public String ordersReport(@RequestParam(required = false) String startDate,
                               @RequestParam(required = false) String endDate,
                               Model model) {

        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate + "T00:00:00") : LocalDateTime.now().minusMonths(1);
        LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate + "T23:59:59") : LocalDateTime.now();

        Map<String, Object> report = reportService.generateOrdersReport(start, end);

        model.addAttribute("report", report);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("pageTitle", "Orders Report - Admin");

        return "admin/orders-report";
    }

    @GetMapping("/reports/bookings")
    public String bookingsReport(@RequestParam(required = false) String startDate,
                                 @RequestParam(required = false) String endDate,
                                 Model model) {

        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate + "T00:00:00") : LocalDateTime.now().minusMonths(1);
        LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate + "T23:59:59") : LocalDateTime.now();

        Map<String, Object> report = reportService.generateBookingsReport(start, end);

        model.addAttribute("report", report);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("pageTitle", "Bookings Report - Admin");

        return "admin/bookings-report";
    }

    @GetMapping("/reports/revenue")
    public String revenueReport(@RequestParam(required = false) String startDate,
                                @RequestParam(required = false) String endDate,
                                Model model) {

        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate + "T00:00:00") : LocalDateTime.now().minusMonths(1);
        LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate + "T23:59:59") : LocalDateTime.now();

        Map<String, Object> report = reportService.generateRevenueReport(start, end);

        model.addAttribute("report", report);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("pageTitle", "Revenue Report - Admin");

        return "admin/revenue-report";
    }

    @GetMapping("/reports/inventory")
    public String inventoryReport(Model model) {
        Map<String, Object> report = reportService.generateInventoryReport();

        model.addAttribute("report", report);
        model.addAttribute("pageTitle", "Inventory Report - Admin");

        return "admin/inventory-report";
    }

    // Add this method to your AdminController.java class

    @PostMapping("/orders/confirm/{id}")
    public String confirmOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // Get the order
            Order order = orderService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Order not found"));

            // Update status to confirmed
            order = orderService.updateStatus(id, Order.OrderStatus.CONFIRMED);

            // Send appropriate email based on order type
            if (isCustomArtOrder(order)) {
                // For custom art orders, send custom art confirmation
                emailService.sendCustomOrderConfirmationEmail(order);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Custom art order confirmed and confirmation email sent to " + order.getCustomerEmail());
            } else {
                // For regular product orders, send regular order confirmation
                emailService.sendOrderConfirmationEmail(order);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Order confirmed and confirmation email sent to " + order.getCustomerEmail());
            }

        } catch (Exception e) {
            log.error("Error confirming order: ", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error confirming order: " + e.getMessage());
        }

        return "redirect:/admin/orders";
    }

    @GetMapping("/reports/export")
    @ResponseBody
    public ResponseEntity<String> exportReports(@RequestParam(required = false) String from,
                                                @RequestParam(required = false) String to) {
        try {
            LocalDateTime startDate = from != null ? LocalDateTime.parse(from + "T00:00:00") : LocalDateTime.now().minusMonths(1);
            LocalDateTime endDate = to != null ? LocalDateTime.parse(to + "T23:59:59") : LocalDateTime.now();

            var orders = orderService.findByDateRange(startDate, endDate);
            var bookings = bookingService.findByDateRange(startDate.toLocalDate(), endDate.toLocalDate());

            StringBuilder csv = new StringBuilder();
            csv.append("Type,ID,Customer,Email,Amount,Status,Date\n");

            // Add orders
            for (Order order : orders) {
                csv.append(String.format("Order,%d,\"%s\",\"%s\",%.2f,\"%s\",\"%s\"\n",
                        order.getId(),
                        escapeCSV(order.getCustomerName()),
                        escapeCSV(order.getCustomerEmail()),
                        order.getTotalAmount(),
                        order.getStatus(),
                        order.getCreatedAt() != null ? order.getCreatedAt().toString() : ""
                ));
            }

            // Add bookings
            for (BookingRequest booking : bookings) {
                csv.append(String.format("Booking,%d,\"%s\",\"%s\",%.2f,\"%s\",\"%s\"\n",
                        booking.getId(),
                        escapeCSV(booking.getCustomerName()),
                        escapeCSV(booking.getCustomerEmail()),
                        booking.getEstimatedPrice() != null ? booking.getEstimatedPrice() : 0.0,
                        booking.getStatus(),
                        booking.getCreatedAt() != null ? booking.getCreatedAt().toString() : ""
                ));
            }

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=reports-export.csv");
            headers.add("Content-Type", "text/csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csv.toString());

        } catch (Exception e) {
            log.error("Error exporting reports", e);
            return ResponseEntity.internalServerError().body("Error exporting reports: " + e.getMessage());
        }
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }

    // Helper method to determine if this is a custom art order
    private boolean isCustomArtOrder(Order order) {
        // Check if the product category is CUSTOM
        if (order.getProduct() != null &&
                order.getProduct().getCategory() == Product.ProductCategory.CUSTOM) {
            return true;
        }

        // Check if the product title contains "custom" (case insensitive)
        if (order.getProduct() != null &&
                order.getProduct().getTitle().toLowerCase().contains("custom")) {
            return true;
        }

        // You can add other logic here based on your business rules
        // For example, check order amount, customer email patterns, etc.

        return false;
    }
}