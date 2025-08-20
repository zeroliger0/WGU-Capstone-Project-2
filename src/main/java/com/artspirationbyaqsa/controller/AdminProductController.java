package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.model.Product.ProductCategory;
import com.artspirationbyaqsa.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private static final Logger log = LoggerFactory.getLogger(AdminProductController.class);

    private final ProductService productService;

    /** LIST with search and filtering support */
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String query,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) String available,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model,
                       HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        // Convert string parameters to proper types
        Product.ProductCategory categoryEnum = null;
        if (category != null && !category.isEmpty()) {
            try {
                categoryEnum = Product.ProductCategory.valueOf(category);
            } catch (IllegalArgumentException e) {
                // Invalid category, ignore
            }
        }

        Boolean availableBoolean = null;
        if (available != null && !available.isEmpty()) {
            availableBoolean = Boolean.valueOf(available);
        }

        // Use admin search (no category exclusions)
        Page<Product> products;
        if (query.isEmpty() && categoryEnum == null && availableBoolean == null) {
            // No filters - show all products
            products = productService.findPage(pageable);
        } else {
            // Apply filters using the search method
            products = productService.searchProducts(query, categoryEnum, null, null, availableBoolean, pageable);
        }

        model.addAttribute("products", products);

        // Add filter values back to model for form
        model.addAttribute("category", category);
        model.addAttribute("available", available);
        model.addAttribute("categories", Product.ProductCategory.values());

        // Manually add CSRF token
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            model.addAttribute("csrfToken", csrfToken.getToken());
            model.addAttribute("csrfParameterName", csrfToken.getParameterName());
        }
        return "admin/products";
    }

    /** CREATE (form) */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", ProductCategory.values());
        return "admin/product-form";
    }

    /** EDIT (form) */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return productService.findById(id)
                .map(p -> {
                    model.addAttribute("product", p);
                    model.addAttribute("categories", ProductCategory.values());
                    return "admin/product-form";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("errorMessage", "Product not found.");
                    return "redirect:/admin/products";
                });
    }

    /** SAVE (create or update) */
    @PostMapping
    public String save(@Valid @ModelAttribute("product") Product product,
                       BindingResult br,
                       RedirectAttributes ra,
                       Model model) {
        if (br.hasErrors()) {
            model.addAttribute("categories", ProductCategory.values());
            return "admin/product-form";
        }
        boolean isNew = (product.getId() == null);
        productService.save(product);
        ra.addFlashAttribute("successMessage", isNew ? "Product created." : "Product updated.");
        return "redirect:/admin/products";
    }

    /** DELETE */
    @PostMapping("/{id}/delete")
    public String deleteProduct(
            @PathVariable Long id,
            @RequestParam(value = "page", required = false) Integer page,
            RedirectAttributes ra) {

        try {
            productService.deleteById(id);
            ra.addFlashAttribute("successMessage", "Product deleted.");
        } catch (NoSuchElementException | org.springframework.dao.EmptyResultDataAccessException ex) {
            ra.addFlashAttribute("errorMessage", "Product not found or already deleted.");
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            ra.addFlashAttribute("errorMessage", "Cannot delete this product because it is referenced by other data.");
        }

        // Preserve current page when returning to list
        return "redirect:/admin/products" + (page != null ? "?page=" + page : "");
    }

    /** EXPORT CSV */
    @GetMapping("/export")
    @ResponseBody
    public ResponseEntity<String> exportProducts(@RequestParam(defaultValue = "csv") String format) {
        try {
            var products = productService.findAll(org.springframework.data.domain.Pageable.unpaged()).getContent();

            StringBuilder csv = new StringBuilder();
            csv.append("ID,Title,Category,Price,Available,Dimensions,Materials,Created\n");

            for (Product product : products) {
                csv.append(String.format("%d,\"%s\",\"%s\",%.2f,%s,\"%s\",\"%s\",\"%s\"\n",
                        product.getId(),
                        escapeCSV(product.getTitle()),
                        product.getCategory(),
                        product.getPrice(),
                        product.getIsAvailable() ? "Yes" : "No",
                        escapeCSV(product.getDimensions()),
                        escapeCSV(product.getMaterials()),
                        product.getCreatedAt() != null ? product.getCreatedAt().toString() : ""
                ));
            }

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=products-export.csv");
            headers.add("Content-Type", "text/csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csv.toString());

        } catch (Exception e) {
            log.error("Error exporting products", e);
            return ResponseEntity.internalServerError().body("Error exporting products: " + e.getMessage());
        }
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}