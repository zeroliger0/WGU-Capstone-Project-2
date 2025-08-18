package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.model.Product.ProductCategory;
import com.artspirationbyaqsa.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    /** LIST with CSRF token support */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model,
                       HttpServletRequest request) {
        Page<Product> products = productService.findPage(PageRequest.of(page, size, Sort.by("createdAt").descending()));
        model.addAttribute("products", products);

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
}