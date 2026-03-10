package com.example.webapp.controller;

import com.example.webapp.service.AuditService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class AuditController {

    @Autowired
    private AuditService auditService;

    private boolean isNotLoggedIn(HttpSession session) {
        return session.getAttribute("loggedIn") == null || !(Boolean) session.getAttribute("loggedIn");
    }

    @GetMapping("/audit")
    public String showAuditPage(HttpSession session, Model model) {
        if (isNotLoggedIn(session)) {
            return "redirect:/login";
        }

        List<AuditService.BankAccountInfo> accountBalances = auditService.getAllAccountBalances();
        BigDecimal totalBalance = auditService.getTotalCurrentBalance();

        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("accountBalances", accountBalances);
        model.addAttribute("accounts", accountBalances);

        return "audit";
    }

    @PostMapping("/audit/add")
    public String addTransaction(@RequestParam Long accountId,
                                 @RequestParam BigDecimal amount,
                                 @RequestParam String type,
                                 @RequestParam String description,

                                 // --- NEW FIELD ---
                                 @RequestParam(required = false) String transactionDate,

                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        if (isNotLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            LocalDate txDate = null;

            if (transactionDate != null && !transactionDate.trim().isEmpty()) {
                txDate = LocalDate.parse(transactionDate);
            }

            // --- Modified to pass transaction date ---
            auditService.saveTransaction(accountId, amount, type, description, txDate);

            redirectAttributes.addFlashAttribute("success", "Transaction added successfully!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "An unexpected error occurred while adding the transaction.");
        }

        return "redirect:/audit";
    }
}
