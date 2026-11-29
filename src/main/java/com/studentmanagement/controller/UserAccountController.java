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
import com.studentmanagement.exception.ProtectedAccountException;
import com.studentmanagement.service.UserAccountService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/accounts")
public class UserAccountController {

    private final UserAccountService accountService;

    public UserAccountController(UserAccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public String accounts(Model model) {
        model.addAttribute("accounts", accountService.getAccounts());
        model.addAttribute("accountForm", new AccountForm());
        return "admin/accounts";
    }

    @PostMapping
    public String addAccount(@Valid @ModelAttribute("accountForm") AccountForm form,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("accounts", accountService.getAccounts());
            form.setPassword(null);
            return "admin/accounts";
        }
        try {
            accountService.addAccount(form.getUsername(), form.getPassword(), form.getRole());
        } catch (DuplicateValueException exception) {
            result.rejectValue(exception.getField(), "duplicate", exception.getMessage());
            model.addAttribute("accounts", accountService.getAccounts());
            form.setPassword(null);
            return "admin/accounts";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Account created.");
        return "redirect:/admin/accounts";
    }

    @PostMapping("/{id}/toggle-enabled")
    public String toggleAccount(
            @PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            accountService.toggleAccountEnabled(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account status updated.");
        } catch (ProtectedAccountException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin/accounts";
    }
}
