package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.model.Product.ProductCategory;
import com.artspirationbyaqsa.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/products") // Add this line
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Public gallery: by default shows ALL non-CUSTOM items (ignores availability)
     * so newly-added products appear immediately. If the user applies filters,
     * we honor them (including availability).
     */
    @GetMapping("/gallery")
    public String gallery(@RequestParam(value = "q", required = false) String q,
                          @RequestParam(value = "category", required = false) ProductCategory category,
                          @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
                          @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
                          @RequestParam(value = "available", required = false) Boolean available,
                          @RequestParam(value = "page", defaultValue = "0") int page,
                          @RequestParam(value = "size", defaultValue = "12") int size,
                          Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        boolean hasFilters =
                (q != null && !q.isBlank()) ||
                        category != null ||
                        minPrice != null ||
                        maxPrice != null ||
                        available != null;

        Page<Product> results = hasFilters
                ? productService.searchProductsPublic(q, category, minPrice, maxPrice, available, pageable)
                : productService.findPublic(pageable);

        model.addAttribute("page", results);
        model.addAttribute("products", results); // Pass the Page object, not just the content

        // Echo filters back to the view so the UI can show current selections
        model.addAttribute("q", q);
        model.addAttribute("query", q); // Add this for template compatibility
        model.addAttribute("category", category);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("available", available);

        // Add categories for the dropdown
        model.addAttribute("categories", ProductCategory.values());

        return "products/gallery";
    }

    /** Typical product detail page (kept simple). */
    @GetMapping("/{id:\\d+}")
    public String show(@PathVariable Long id, Model model) {
        Product product = productService.findById(id).orElse(null);
        if (product == null) return "redirect:/products/gallery"; // Updated redirect
        model.addAttribute("product", product);
        return "product-view";
    }
}