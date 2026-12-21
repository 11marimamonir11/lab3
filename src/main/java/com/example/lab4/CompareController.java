package com.example.lab4;

import com.example.web.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;
import java.util.Optional;

@Controller
public class CompareController {
    private final ReportRepository repository;
    private final ComparisonService service;

    public CompareController(ReportRepository repository, ComparisonService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping("/compare")
    public String page(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser user,
                       @RequestParam(name = "report", required = false) Long reportId, Model model) {
        CompareForm form = new CompareForm();
        if (reportId != null) {
            Report report = repository.findReport(reportId, user.id())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            form.setVersionA(report.versionA().id());
            form.setVersionB(report.versionB().id());
            form.getR().add(report.r());
            model.addAttribute("report", report);
            model.addAttribute("points", repository.findPoints(report.id()));
            model.addAttribute("outline", VariantArea.outline(report.r()));
            model.addAttribute("transformA", VariantArea.transform(report.versionA()));
            model.addAttribute("transformB", VariantArea.transform(report.versionB()));
        }
        model.addAttribute("form", form);
        return show(model);
    }

    @PostMapping("/compare")
    public String compare(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser user,
                          @Valid @ModelAttribute("form") CompareForm form, BindingResult errors, Model model) {
        Optional<AreaVersionInfo> a = Optional.ofNullable(form.getVersionA()).flatMap(repository::findVersion);
        Optional<AreaVersionInfo> b = Optional.ofNullable(form.getVersionB()).flatMap(repository::findVersion);
        if (form.getVersionA() != null && a.isEmpty()) {
            errors.rejectValue("versionA", "missing", "Такой версии нет");
        }
        if (form.getVersionB() != null && b.isEmpty()) {
            errors.rejectValue("versionB", "missing", "Такой версии нет");
        }
        if (form.getVersionA() != null && Objects.equals(form.getVersionA(), form.getVersionB())) {
            errors.rejectValue("versionB", "same", "Версии A и B должны быть разными");
        }
        if (form.getR() != null && !VariantArea.R_VALUES.containsAll(form.getR())) {
            errors.rejectValue("r", "allowed", "R должен быть одним из: 1, 1.5, 2, 2.5, 3");
        }
        if (errors.hasErrors()) {
            return show(model);
        }
        long reportId = service.compare(user.id(), a.orElseThrow(), b.orElseThrow(), form.getR().getFirst());
        return "redirect:/lab4/compare?report=" + reportId;
    }

    private String show(Model model) {
        model.addAttribute("versions", repository.findVersions());
        model.addAttribute("rValues", VariantArea.R_VALUES);
        model.addAttribute("pointCount", VariantArea.X_VALUES.size() * VariantArea.Y_VALUES.size());
        return "compare";
    }
}