package com.example.webapp.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class RevenueController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MMM yyyy");

    // একটি সাধারণ ইউটিলিটি যা সেশন চেক করে
    private boolean isNotLoggedIn(HttpSession session) {
        return session.getAttribute("loggedIn") == null || !(Boolean) session.getAttribute("loggedIn");
    }

    /**
     * রেভিনিউ পারফরম্যান্স ড্যাশবোর্ড দেখায় এবং চার্টের জন্য ডেটা প্রদান করে।
     */
    @GetMapping("/revenue")
    public String showRevenuePage(HttpSession session, Model model) {
        if (isNotLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            // ১. মাসিক রেভিনিউ ডেটা (লাইন চার্টের জন্য)
            // এটি সাধারণত সার্ভিস থেকে আসে, এখানে ডামি ডেটা তৈরি করা হলো
            List<Map<String, Object>> monthlyData = generateMonthlyRevenueData();
            String monthlyRevenueDataJson = objectMapper.writeValueAsString(monthlyData);
            model.addAttribute("monthlyRevenueDataJson", monthlyRevenueDataJson);

            // ২. বাৎসরিক রেভিনিউ ডেটা (বার চার্টের জন্য)
            List<Map<String, Object>> yearlyData = generateYearlyRevenueData();
            String yearlyRevenueDataJson = objectMapper.writeValueAsString(yearlyData);
            model.addAttribute("yearlyRevenueDataJson", yearlyRevenueDataJson);
            
        } catch (JsonProcessingException e) {
            System.err.println("Error processing JSON: " + e.getMessage());
            model.addAttribute("monthlyRevenueDataJson", "[]");
            model.addAttribute("yearlyRevenueDataJson", "[]");
        }

        // নেভিগেশন হাইলাইট করার জন্য
        model.addAttribute("activePage", "revenue");

        return "revenue-performance"; // revenue-performance.html টেমপ্লেট লোড করবে
    }

    // --- ডামি ডেটা তৈরির লজিক (Dummy Data Generation Logic) ---

    /**
     * গত ৬ মাসের ডামি মাসিক রেভিনিউ ডেটা তৈরি করে।
     */
    private List<Map<String, Object>> generateMonthlyRevenueData() {
        List<Map<String, Object>> data = new ArrayList<>();
        YearMonth currentMonth = YearMonth.now();
        long baseValue = 150000;

        for (int i = 5; i >= 0; i--) {
            YearMonth targetMonth = currentMonth.minusMonths(i);
            long revenue = baseValue + (i * 25000) + (long)(Math.random() * 10000); // ক্রমবর্ধমান রেভিনিউ
            
            Map<String, Object> entry = new HashMap<>();
            entry.put("label", targetMonth.format(MONTH_FORMATTER));
            entry.put("value", revenue);
            data.add(entry);
        }
        return data;
    }

    /**
     * গত ৫ বছরের ডামি বাৎসরিক রেভিনিউ ডেটা তৈরি করে।
     */
    private List<Map<String, Object>> generateYearlyRevenueData() {
        List<Map<String, Object>> data = new ArrayList<>();
        int currentYear = LocalDate.now().getYear();
        long baseValue = 2000000;

        for (int i = 4; i >= 0; i--) {
            int targetYear = currentYear - i;
            long revenue = baseValue + (i * 500000) + (long)(Math.random() * 50000); // ক্রমবর্ধমান রেভিনিউ
            
            Map<String, Object> entry = new HashMap<>();
            entry.put("label", String.valueOf(targetYear));
            entry.put("value", revenue);
            data.add(entry);
        }
        return data;
    }
}