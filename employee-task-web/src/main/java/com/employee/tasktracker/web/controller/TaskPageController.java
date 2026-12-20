package com.employee.tasktracker.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tasks")
public class TaskPageController {

    @Value("${app.api.base-url:http://localhost:8081}")
    private String apiBaseUrl;

    @GetMapping
    public String myTasks(Model model) {
        model.addAttribute("pageTitle", "Employee Task Tracker");
        model.addAttribute("activePage", "tasks");
        model.addAttribute("apiBaseUrl", apiBaseUrl);
        return "my-tasks";
    }

    @GetMapping("/add")
    public String addTaskPage(Model model) {
        model.addAttribute("pageTitle", "Employee Task Tracker");
        model.addAttribute("activePage", "add-task");
        model.addAttribute("apiBaseUrl", apiBaseUrl);
        return "add-task";
    }

    @GetMapping("/edit/{id}")
    public String editTaskPage(@PathVariable String id, Model model) {
        model.addAttribute("pageTitle", "Employee Task Tracker");
        model.addAttribute("activePage", "tasks");
        model.addAttribute("taskId", id);
        model.addAttribute("apiBaseUrl", apiBaseUrl);
        return "edit-task";
    }
}
