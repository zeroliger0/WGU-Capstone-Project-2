package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final ProductService productService;

    @Autowired
    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // Only non-CUSTOM items
        List<Product> featured = productService.findFeaturedPublic(8);
        model.addAttribute("featured", featured);
        // Keep old attribute name too, to avoid template changes
        model.addAttribute("featuredProducts", featured);

        model.addAttribute("pageTitle", "Artspiration by Aqsa - Custom Art & Events");
        return "index";
    }
}
