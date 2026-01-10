package com.artspirationbyaqsa.web.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public class CustomRequestForm {

    @NotBlank(message = "Please enter your name")
    private String name;

    @NotBlank(message = "Please enter an email")
    @Email(message = "Please enter a valid email")
    private String email;

    private String phone;

    // keep optional; if you want strict URL validation later, add a regex @Pattern
    private String referenceUrl;

    @NotBlank(message = "Please describe your piece")
    @Size(max = 5000, message = "Please keep your description under 5000 characters")
    private String details;

    @NotBlank(message = "Please choose a size")
    private String size;

    // Checkbox list maps here automatically
    private List<String> materials;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate neededBy;

    @AssertTrue(message = "You must accept the terms")
    private boolean terms;

    // getters & setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getReferenceUrl() { return referenceUrl; }
    public void setReferenceUrl(String referenceUrl) { this.referenceUrl = referenceUrl; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public List<String> getMaterials() { return materials; }
    public void setMaterials(List<String> materials) { this.materials = materials; }

    public LocalDate getNeededBy() { return neededBy; }
    public void setNeededBy(LocalDate neededBy) { this.neededBy = neededBy; }

    public boolean isTerms() { return terms; }
    public void setTerms(boolean terms) { this.terms = terms; }
}
