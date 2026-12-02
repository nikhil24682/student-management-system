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

import com.studentmanagement.exception.DuplicateValueException;
import com.studentmanagement.service.AcademicCatalogService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AcademicCatalogController {

    private final AcademicCatalogService catalogService;

    public AcademicCatalogController(AcademicCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/programs")
    public String programs(Model model) {
        populatePrograms(model);
        return "admin/programs";
    }

    @PostMapping("/programs")
    public String addProgram(@Valid @ModelAttribute("programForm") ProgramForm form,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populatePrograms(model);
            return "admin/programs";
        }
        try {
            catalogService.addProgram(form.getCode(), form.getName(), form.getBranchCode());
        } catch (DuplicateValueException exception) {
            result.rejectValue(exception.getField(), "duplicate", exception.getMessage());
            populatePrograms(model);
            return "admin/programs";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Program added.");
        return "redirect:/admin/programs";
    }

    @PostMapping("/programs/{id}/branch-code")
    public String updateProgramBranchCode(@PathVariable Integer id,
                                          @org.springframework.web.bind.annotation.RequestParam
                                                  String branchCode,
                                          RedirectAttributes redirectAttributes) {
        try {
            catalogService.updateProgramBranchCode(id, branchCode);
            redirectAttributes.addFlashAttribute("successMessage", "Program branch code updated.");
        } catch (DuplicateValueException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin/programs";
    }

    @PostMapping("/program-academic-periods")
    public String addProgramAcademicPeriod(
            @Valid @ModelAttribute("programAcademicPeriodForm")
                    ProgramAcademicPeriodForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populatePrograms(model);
            return "admin/programs";
        }
        try {
            catalogService.addProgramAcademicPeriod(
                    form.getProgramId(), form.getAcademicPeriodId());
        } catch (DuplicateValueException exception) {
            result.rejectValue(exception.getField(), "duplicate", exception.getMessage());
            populatePrograms(model);
            return "admin/programs";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Program period association added.");
        return "redirect:/admin/programs";
    }

    @PostMapping("/program-academic-periods/{id}/toggle-active")
    public String toggleProgramAcademicPeriod(@PathVariable Integer id,
                                               RedirectAttributes redirectAttributes) {
        catalogService.toggleProgramAcademicPeriod(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Program period association status updated.");
        return "redirect:/admin/programs";
    }

    @PostMapping("/programs/{id}/toggle-active")
    public String toggleProgram(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        catalogService.toggleProgramActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Program status updated.");
        return "redirect:/admin/programs";
    }

    @GetMapping("/academic-periods")
    public String academicPeriods(Model model) {
        model.addAttribute("academicPeriods", catalogService.getAcademicPeriods());
        model.addAttribute("academicPeriodForm", new AcademicPeriodForm());
        return "admin/academic-periods";
    }

    @PostMapping("/academic-periods")
    public String addAcademicPeriod(
            @Valid @ModelAttribute("academicPeriodForm") AcademicPeriodForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("academicPeriods", catalogService.getAcademicPeriods());
            return "admin/academic-periods";
        }
        try {
            catalogService.addAcademicPeriod(form.getName());
        } catch (DuplicateValueException exception) {
            result.rejectValue(exception.getField(), "duplicate", exception.getMessage());
            model.addAttribute("academicPeriods", catalogService.getAcademicPeriods());
            return "admin/academic-periods";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Academic period added.");
        return "redirect:/admin/academic-periods";
    }

    @PostMapping("/academic-periods/{id}/toggle-active")
    public String toggleAcademicPeriod(
            @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        catalogService.toggleAcademicPeriodActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Academic period status updated.");
        return "redirect:/admin/academic-periods";
    }

    private void populatePrograms(Model model) {
        model.addAttribute("programs", catalogService.getPrograms());
        model.addAttribute("academicPeriods", catalogService.getAcademicPeriods());
        model.addAttribute("programAcademicPeriods", catalogService.getAllProgramAcademicPeriods());
        if (!model.containsAttribute("programForm")) {
            model.addAttribute("programForm", new ProgramForm());
        }
        if (!model.containsAttribute("programAcademicPeriodForm")) {
            model.addAttribute("programAcademicPeriodForm", new ProgramAcademicPeriodForm());
        }
    }
}
