package com.employee.tasktracker.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Value("${app.api.base-url:http://localhost:8081}")
    private String apiBaseUrl;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("pageTitle", "Employee Task Tracker");
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("apiBaseUrl", apiBaseUrl);
        return "dashboard";
    }
}
