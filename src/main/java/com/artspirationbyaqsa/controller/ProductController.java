package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * Product controller for gallery and product management
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/gallery")
    public String gallery(@RequestParam(defaultValue = "") String query,
                          @RequestParam(required = false) Product.ProductCategory category,
                          @RequestParam(required = false) BigDecimal minPrice,
                          @RequestParam(required = false) BigDecimal maxPrice,
                          @RequestParam(required = false) Boolean available,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "12") int size,
                          Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Product> products = productService.searchProducts(query, category, minPrice, maxPrice, available, pageable);

        model.addAttribute("products", products);
        model.addAttribute("query", query);
        model.addAttribute("category", category);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("available", available);
        model.addAttribute("categories", Product.ProductCategory.values());
        model.addAttribute("pageTitle", "Art Gallery - Artspiration by Aqsa");

        return "products/gallery";
    }

    @GetMapping("/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            model.addAttribute("product", product.get());
            model.addAttribute("pageTitle", product.get().getTitle() + " - Artspiration by Aqsa");
            return "products/details";
        } else {
            return "redirect:/products/gallery";
        }
    }

    @GetMapping("/category/{category}")
    public String productsByCategory(@PathVariable Product.ProductCategory category, Model model) {
        model.addAttribute("products", productService.findByCategory(category));
        model.addAttribute("category", category);
        model.addAttribute("pageTitle", category.name() + " - Artspiration by Aqsa");
        return "products/category";
    }
}