package com.example.studentmanagement.controller;

import com.example.studentmanagement.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ReportService reportService;

    public HomeController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("stats", reportService.getDashboardStats());
        model.addAttribute("topPerformers", reportService.getTopPerformers(5));
        return "dashboard";
    }
}

