package com.example.webapp.controller;

import com.example.webapp.model.Expense;
import com.example.webapp.model.Category;
import com.example.webapp.service.ExpenseService;
import com.example.webapp.service.AuditService;
import com.example.webapp.service.CategoryService;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;


@Controller
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private AuditService auditService;

    @Autowired
    private CategoryService categoryService;

    private boolean isNotLoggedIn(HttpSession session) {
        return session.getAttribute("loggedIn") == null;
    }

    // -----------------------------------------------
    // SHOW EXPENSES PAGE (WITH CATEGORY FILTER SUPPORT)
    // -----------------------------------------------
    @GetMapping("/expenses")
    public String showExpensesPage(@RequestParam Optional<LocalDate> startDate,
                                   @RequestParam Optional<LocalDate> endDate,
                                   @RequestParam(required = false) Long categoryId,
                                   HttpSession session,
                                   Model model) {

        if (isNotLoggedIn(session)) {
            return "redirect:/login";
        }
        // ⭐ NEW CODE START: Dev Role-এর জন্য অ্যাক্সেস ব্লক
        String userRole = (String) session.getAttribute("userRole"); 
        
        if ("Dev".equalsIgnoreCase(userRole)) {
            // যদি অ্যাক্সেস না থাকে, তবে ড্যাশবোর্ডে রিডাইরেক্ট করুন
            return "redirect:/upload?error=Access%20Denied%20to%20My%20Expenses"; 
        }
        // ⭐ NEW CODE END
        LocalDate start = startDate.orElse(LocalDate.now());
        LocalDate end = endDate.orElse(LocalDate.now());

        if (start.isAfter(end)) {
            LocalDate temp = start;
            start = end;
            end = temp;
        }

        // -----------------------------------------------
        // LOAD EXPENSES WITH OR WITHOUT CATEGORY FILTER
        // -----------------------------------------------
        List<Expense> expenses;

        if (categoryId != null) {
            expenses = expenseService.getExpensesByCategoryAndDate(start, end, categoryId);
        } else {
            expenses = expenseService.getExpensesBetweenDates(start, end);
        }

        // -----------------------------------------------
        // TOTAL EXPENSE CALCULATION (RESPECT CATEGORY FILTER)
        // -----------------------------------------------
        BigDecimal total;

        if (categoryId != null) {
            total = expenseService.getTotalExpenseForCategoryAndDate(start, end, categoryId);
        } else {
            total = expenseService.getTotalExpenseForDate(start, end);
        }

        List<Category> categories = categoryService.findAll();
        List<AuditService.BankAccountInfo> accounts = auditService.getAllAccountBalances();

        model.addAttribute("totalExpense", total);
        model.addAttribute("expenses", expenses);
        model.addAttribute("expenseCategories", categories);
        model.addAttribute("accountBalances", accounts);
        model.addAttribute("startDate", start);
        model.addAttribute("endDate", end);
        model.addAttribute("selectedCategory", categoryId);
		model.addAttribute("currentUserRole", userRole); 
        model.addAttribute("currentPage", "/expenses");

        return "expenses";
    }

    // -----------------------------------------------
    // ADD EXPENSE
    // -----------------------------------------------
    @PostMapping("/expenses/add")
    public String addExpense(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expenseDate,
                             @RequestParam BigDecimal amount,
                             @RequestParam String name,
                             @RequestParam(required = false) String remark,
                             @RequestParam Long accountId,
                             @RequestParam Long bankAccountId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        if (isNotLoggedIn(session)) {
            return "redirect:/login";
        }
        // ⭐ NEW CODE START: Dev Role-এর জন্য অ্যাক্সেস ব্লক
        String userRole = (String) session.getAttribute("userRole"); 
        if ("Dev".equalsIgnoreCase(userRole)) {
            redirectAttributes.addFlashAttribute("error", "Access Denied to add expenses.");
            return "redirect:/upload";
        }
        // ⭐ NEW CODE END
        try {
            Expense exp = new Expense();
            exp.setExpenseDate(expenseDate);
            exp.setAmount(amount);
            exp.setName(name);
            exp.setRemark(remark);
            exp.setAccountId(accountId);

            expenseService.saveExpense(exp, bankAccountId);

            redirectAttributes.addFlashAttribute("success", "Expense added successfully!");

        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/expenses";
    }

    // -----------------------------------------------
    // DOWNLOAD MONTHLY REPORT
    // -----------------------------------------------
    @GetMapping("/expenses/report")
    public ResponseEntity<ByteArrayResource> downloadMonthlyReport(@RequestParam String monthYear) {
		
		
        
     

        YearMonth ym;

        try {
            ym = YearMonth.parse(monthYear, DateTimeFormatter.ofPattern("yyyy-MM"));
        } catch (Exception ex) {
            ym = YearMonth.now();
        }

        String filename = "Monthly_Expense_Report_" + ym.format(DateTimeFormatter.ofPattern("yyyyMM")) + ".xlsx";

        try {
            ByteArrayOutputStream out = expenseService.generateMonthlyReport(ym);
            ByteArrayResource resource = new ByteArrayResource(out.toByteArray());

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
