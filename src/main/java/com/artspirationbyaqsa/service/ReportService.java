package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.BookingRequest;
import com.artspirationbyaqsa.model.Order;
import com.artspirationbyaqsa.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Report service for generating business analytics
 */
@Service
public class ReportService {

    private final OrderService orderService;
    private final BookingService bookingService;
    private final ProductService productService;

    @Autowired
    public ReportService(OrderService orderService, BookingService bookingService, ProductService productService) {
        this.orderService = orderService;
        this.bookingService = bookingService;
        this.productService = productService;
    }

    public Map<String, Object> generateOrdersReport(LocalDateTime startDate, LocalDateTime endDate) {
        List<Order> orders = orderService.findByDateRange(startDate, endDate);

        Map<String, Object> report = new HashMap<>();
        report.put("title", "Orders Report - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        report.put("generatedAt", LocalDateTime.now());
        report.put("type", "orders");
        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("totalRecords", orders.size());
        report.put("data", orders);

        // Summary statistics
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalOrders", orders.size());
        summary.put("pendingOrders", orders.stream().filter(o -> o.getStatus() == Order.OrderStatus.PENDING).count());
        summary.put("completedOrders", orders.stream().filter(o -> o.getStatus() == Order.OrderStatus.DELIVERED).count());
        summary.put("totalRevenue", orders.stream()
                .filter(o -> o.getStatus() != Order.OrderStatus.CANCELLED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        report.put("summary", summary);
        return report;
    }

    public Map<String, Object> generateBookingsReport(LocalDateTime startDate, LocalDateTime endDate) {
        List<BookingRequest> bookings = bookingService.findByDateRange(startDate.toLocalDate(), endDate.toLocalDate());

        // Also get bookings by creation date for reports
        Page<BookingRequest> bookingsByCreatedDate = bookingService.searchBookings(null, startDate, endDate, null,
                org.springframework.data.domain.PageRequest.of(0, 1000));
        List<BookingRequest> allBookings = bookingsByCreatedDate.getContent();

        Map<String, Object> report = new HashMap<>();
        report.put("title", "Bookings Report - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        report.put("generatedAt", LocalDateTime.now());
        report.put("type", "bookings");
        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("totalRecords", allBookings.size());
        report.put("data", allBookings);

        // Summary statistics
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalBookings", allBookings.size());
        summary.put("pendingBookings", allBookings.stream().filter(b -> b.getStatus() == BookingRequest.BookingStatus.PENDING).count());
        summary.put("confirmedBookings", allBookings.stream().filter(b -> b.getStatus() == BookingRequest.BookingStatus.CONFIRMED).count());
        summary.put("totalEstimatedRevenue", allBookings.stream()
                .filter(b -> b.getStatus() == BookingRequest.BookingStatus.COMPLETED && b.getEstimatedPrice() != null)
                .map(BookingRequest::getEstimatedPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        report.put("summary", summary);
        return report;
    }

    public Map<String, Object> generateRevenueReport(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal orderRevenue = orderService.calculateTotalRevenue(startDate, endDate);

        Page<BookingRequest> bookingsByCreatedDate = bookingService.searchBookings(null, startDate, endDate, null,
                org.springframework.data.domain.PageRequest.of(0, 1000));
        List<BookingRequest> completedBookings = bookingsByCreatedDate.getContent().stream()
                .filter(b -> b.getStatus() == BookingRequest.BookingStatus.COMPLETED)
                .toList();

        BigDecimal bookingRevenue = completedBookings.stream()
                .map(BookingRequest::getEstimatedPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> report = new HashMap<>();
        report.put("title", "Revenue Report - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        report.put("generatedAt", LocalDateTime.now());
        report.put("type", "revenue");
        report.put("startDate", startDate);
        report.put("endDate", endDate);

        List<Map<String, Object>> revenueData = new ArrayList<>();

        Map<String, Object> ordersData = new HashMap<>();
        ordersData.put("source", "Orders");
        ordersData.put("amount", orderRevenue);
        ordersData.put("count", orderService.findByDateRange(startDate, endDate).size());
        revenueData.add(ordersData);

        Map<String, Object> bookingsData = new HashMap<>();
        bookingsData.put("source", "Bookings");
        bookingsData.put("amount", bookingRevenue);
        bookingsData.put("count", completedBookings.size());
        revenueData.add(bookingsData);

        Map<String, Object> totalData = new HashMap<>();
        totalData.put("source", "Total");
        totalData.put("amount", orderRevenue.add(bookingRevenue));
        totalData.put("count", orderService.findByDateRange(startDate, endDate).size() + completedBookings.size());
        revenueData.add(totalData);

        report.put("data", revenueData);
        report.put("totalRecords", revenueData.size());

        return report;
    }

    public Map<String, Object> generateInventoryReport() {
        List<Product> products = productService.findAll(Pageable.unpaged()).getContent();

        Map<String, Object> report = new HashMap<>();
        report.put("title", "Inventory Report - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        report.put("generatedAt", LocalDateTime.now());
        report.put("type", "inventory");
        report.put("totalRecords", products.size());

        // Add status information to products
        List<Map<String, Object>> inventoryData = products.stream().map(product -> {
            Map<String, Object> productData = new HashMap<>();
            productData.put("id", product.getId());
            productData.put("title", product.getTitle());
            productData.put("category", product.getCategory());
            productData.put("price", product.getPrice());
            productData.put("status", product.getIsAvailable() ? "Available" : "Unavailable");
            productData.put("createdAt", product.getCreatedAt());
            return productData;
        }).toList();

        report.put("data", inventoryData);

        // Summary statistics
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalProducts", products.size());
        summary.put("availableProducts", products.stream().filter(Product::getIsAvailable).count());
        summary.put("unavailableProducts", products.stream().filter(p -> !p.getIsAvailable()).count());
        summary.put("calligraphyCount", productService.countByCategory(Product.ProductCategory.CALLIGRAPHY));
        summary.put("paintingCount", productService.countByCategory(Product.ProductCategory.PAINTING));
        summary.put("customCount", productService.countByCategory(Product.ProductCategory.CUSTOM));

        report.put("summary", summary);
        return report;
    }
}