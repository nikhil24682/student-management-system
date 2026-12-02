package com.studentmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.studentmanagement.exception.LifecycleConflictException;
import com.studentmanagement.service.StudentStatusAdminService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/lifecycle/statuses")
public class StudentStatusAdminController {

    private final StudentStatusAdminService statusService;

    public StudentStatusAdminController(StudentStatusAdminService statusService) {
        this.statusService = statusService;
    }

    @GetMapping
    public String statuses(Model model) {
        populatePage(model);
        return "admin/lifecycle-statuses";
    }

    @PostMapping
    public String addStatus(@Valid @ModelAttribute("statusForm") CustomStudentStatusForm form,
                            BindingResult result, Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populatePage(model);
            return "admin/lifecycle-statuses";
        }
        try {
            statusService.addCustomStatus(form.getName(), form.getDescription());
        } catch (LifecycleConflictException exception) {
            result.reject("status", exception.getMessage());
            populatePage(model);
            return "admin/lifecycle-statuses";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Custom student status added.");
        return "redirect:/admin/lifecycle/statuses";
    }

    @PostMapping("/transitions")
    public String addTransition(
            @Valid @ModelAttribute("transitionForm") StudentStatusRuleForm form,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populatePage(model);
            return "admin/lifecycle-statuses";
        }
        try {
            statusService.addCustomTransition(form.getFromStatusCode(),
                    form.getToStatusCode(), form.isReasonRequired());
        } catch (LifecycleConflictException exception) {
            result.reject("transition", exception.getMessage());
            populatePage(model);
            return "admin/lifecycle-statuses";
        }
        redirectAttributes.addFlashAttribute("successMessage",
                "Custom status transition added.");
        return "redirect:/admin/lifecycle/statuses";
    }

    @PostMapping("/{statusCode}/deactivate")
    public String deactivateStatus(@PathVariable String statusCode,
                                   RedirectAttributes redirectAttributes) {
        statusService.deactivateStatus(statusCode);
        redirectAttributes.addFlashAttribute("successMessage", "Status deactivated.");
        return "redirect:/admin/lifecycle/statuses";
    }

    @PostMapping("/transitions/{fromStatusCode}/{toStatusCode}/deactivate")
    public String deactivateTransition(@PathVariable String fromStatusCode,
                                       @PathVariable String toStatusCode,
                                       RedirectAttributes redirectAttributes) {
        statusService.deactivateTransition(fromStatusCode, toStatusCode);
        redirectAttributes.addFlashAttribute("successMessage", "Status transition deactivated.");
        return "redirect:/admin/lifecycle/statuses";
    }

    private void populatePage(Model model) {
        model.addAttribute("statuses", statusService.getStatuses());
        model.addAttribute("rules", statusService.getRules());
        if (!model.containsAttribute("statusForm")) {
            model.addAttribute("statusForm", new CustomStudentStatusForm());
        }
        if (!model.containsAttribute("transitionForm")) {
            model.addAttribute("transitionForm", new StudentStatusRuleForm());
        }
    }
}
