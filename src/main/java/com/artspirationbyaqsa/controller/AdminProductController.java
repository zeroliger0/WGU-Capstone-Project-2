package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.model.Product.ProductCategory;
import com.artspirationbyaqsa.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    /** LIST (make sure AdminController isn't also mapping GET /admin/products) */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        Page<Product> products = productService.findPage(PageRequest.of(page, size, Sort.by("createdAt").descending()));
        model.addAttribute("products", products); // template can use totalElements, totalPages, content, etc.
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

    /** SAVE (create or update — single endpoint) */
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
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        productService.deleteById(id);
        ra.addFlashAttribute("successMessage", "Product deleted.");
        return "redirect:/admin/products";
    }
}
