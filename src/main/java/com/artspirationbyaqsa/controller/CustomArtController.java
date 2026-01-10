package com.artspirationbyaqsa.controller;

import com.artspirationbyaqsa.web.dto.CustomRequestForm;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CustomArtController {

    private static final Logger log = LoggerFactory.getLogger(CustomArtController.class);

    @GetMapping("/custom-request")
    public String showForm(Model model) {
        if (!model.containsAttribute("customRequest")) {
            model.addAttribute("customRequest", new CustomRequestForm());
        }
        return "custom-request"; // resolves src/main/resources/templates/custom-request.html
    }

    @PostMapping("/custom-request")
    public String submit(
            @Valid @ModelAttribute("customRequest") CustomRequestForm form,
            BindingResult binding,
            RedirectAttributes ra) {

        if (binding.hasErrors()) {
            // Return the same view so field values & validation errors show
            return "custom-request";
        }

        // TODO: optionally persist to DB or send an email
        log.info("Custom art request received: name={}, email={}, size={}, materials={}, neededBy={}",
                form.getName(), form.getEmail(), form.getSize(), form.getMaterials(), form.getNeededBy());

        ra.addFlashAttribute("success",
                "Thanks! I received your request and will reply within 24–48 hours.");
        return "redirect:/custom-request";
    }
}
