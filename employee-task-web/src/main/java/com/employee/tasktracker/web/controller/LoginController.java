package com.employee.tasktracker.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * MVC controller for public authentication pages (login and register).
 * Passes only the API base URL so frontend JavaScript can call the backend API server.
 */
@Controller
public class LoginController {

    @Value("${app.api.base-url:http://localhost:8081}")
    private String apiBaseUrl;

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("apiBaseUrl", apiBaseUrl);
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("apiBaseUrl", apiBaseUrl);
        return "register";
    }
}
