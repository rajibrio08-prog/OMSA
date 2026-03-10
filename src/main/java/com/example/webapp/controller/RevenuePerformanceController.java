package com.example.webapp.controller;

import com.example.webapp.model.RevenueEntry;
import com.example.webapp.service.RevenueService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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
public class RevenuePerformanceController {

    @Autowired
    private RevenueService revenueService;

    // বিদ্যমান ইউটিলিটি মেথড
    private boolean isNotLoggedIn(HttpSession session) {
        return session.getAttribute("loggedIn") == null || !(Boolean) session.getAttribute("loggedIn");
    }

    /**
     * GET /revenue-performance: রাজস্বের ডেটা এন্ট্রি ফর্ম এবং চার্ট দেখায়।
     */
    @GetMapping("/revenue-performance")
    public String showRevenuePerformancePage(HttpSession session, Model model) {
        if (isNotLoggedIn(session)) {
            return "redirect:/login";
        }

        // চার্টের জন্য সমন্বিত ডেটা নিয়ে আসা
        List<RevenueService.ProductRevenue> productRevenueSummary = revenueService.getProductRevenueSummary();
        List<RevenueService.MonthlyRevenue> monthlyRevenueSummary = revenueService.getMonthlyRevenueSummary();

        // Thymeleaf টেমপ্লেটের জন্য ডেটা মডেল-এ যোগ করা
        model.addAttribute("productRevenue", productRevenueSummary);
        model.addAttribute("monthlyRevenue", monthlyRevenueSummary);
        
        return "revenue-performance"; // src/main/resources/templates/revenue-performance.html লোড করবে
    }

    /**
     * POST /revenue-performance/add: নতুন রাজস্ব এন্ট্রি সংরক্ষণ করে।
     */
    @PostMapping("/revenue-performance/add")
    public String addRevenueEntry(@RequestParam String productName,
                                @RequestParam BigDecimal revenueAmount,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate saleDate,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        if (isNotLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            RevenueEntry newEntry = new RevenueEntry();
            newEntry.setProductName(productName);
            newEntry.setRevenueAmount(revenueAmount);
            newEntry.setSaleDate(saleDate);

            revenueService.saveRevenueEntry(newEntry);

            redirectAttributes.addFlashAttribute("success", "Revenue entry saved successfully!");

        } catch (Exception e) {
            System.err.println("Error saving revenue entry: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error saving revenue entry: " + e.getMessage());
        }

        return "redirect:/revenue-performance";
    }
}