package com.example.lab4;

import com.example.web.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
@Controller
public class ReportsController {
    private final ReportRepository repository;
    private final ComparisonService service;

    public ReportsController(ReportRepository repository, ComparisonService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping("/reports")
    public String reports(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser user, Model model) {
        model.addAttribute("reports", repository.findReports(user.id()));
        model.addAttribute("stats", repository.stats(user.id()));
        model.addAttribute("lastCleanup", repository.lastCleanup(user.id()).orElse(null));
        return "reports";
    }
    @PostMapping("/reports/clear")
    public String clear(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser user) {
        service.clear(user.id());
        return "redirect:/lab4/reports";
    }
}