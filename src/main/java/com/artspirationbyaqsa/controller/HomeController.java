package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.model.Product;
import com.artspirationbyaqsa.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

/**
 * Home page controller
 */
@Controller
public class HomeController {

    private final ProductService productService;

    @Autowired
    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Product> featuredProducts = productService.findFeaturedProducts();
        model.addAttribute("featuredProducts", featuredProducts);
        model.addAttribute("pageTitle", "Artspiration by Aqsa - Custom Art & Events");
        return "index";
    }
}