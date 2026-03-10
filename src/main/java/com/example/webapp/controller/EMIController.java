package com.example.webapp.controller;

import com.example.webapp.model.EMI;
import com.example.webapp.service.EMIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/emi")
public class EMIController {

    @Autowired
    private EMIService emiService;

    // List page
    @GetMapping
    public String listEmis(Model model) {
        model.addAttribute("emiList", emiService.listAll());
        return "emi";
    }

    // Add new EMI (POST)
    @PostMapping("/add")
    public String addEmi(
            @RequestParam String loanType,
            @RequestParam String loanName,
            @RequestParam BigDecimal emiAmount,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate currentEmiDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate emiEndDate
    ) {
        EMI emi = new EMI();
        emi.setLoanType(loanType);
        emi.setLoanName(loanName);
        emi.setEmiAmount(emiAmount);
        emi.setCurrentEmiDate(currentEmiDate);
        emi.setEmiEndDate(emiEndDate);

        emi.setCurrentStatus("Pending");
        emi.setColor("YELLOW");

        emiService.save(emi);
        return "redirect:/emi";
    }

    // Delete
    @PostMapping("/delete/{id}")
    public String deleteEmi(@PathVariable Long id) {
        emiService.deleteById(id);
        return "redirect:/emi";
    }

    // Edit page
    @GetMapping("/edit/{id}")
    public String editEmiForm(@PathVariable Long id, Model model) {
        Optional<EMI> opt = emiService.findById(id);
        if (opt.isPresent()) {
            model.addAttribute("emi", opt.get());
            return "emi-edit";
        }
        return "redirect:/emi";
    }

    // Update EMI (POST)
    @PostMapping("/update")
    public String updateEmi(
            @RequestParam Long id,
            @RequestParam String loanType,
            @RequestParam String loanName,
            @RequestParam BigDecimal emiAmount,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate currentEmiDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate emiEndDate
    ) {
        Optional<EMI> opt = emiService.findById(id);
        if (opt.isPresent()) {
            EMI emi = opt.get();
            emi.setLoanType(loanType);
            emi.setLoanName(loanName);
            emi.setEmiAmount(emiAmount);
            emi.setCurrentEmiDate(currentEmiDate);
            emi.setEmiEndDate(emiEndDate);
            emiService.save(emi);
        }
        return "redirect:/emi";
    }

    // Pay EMI - receives payment method from modal
  @PostMapping("/pay/{id}")
public String payEmi(@PathVariable Long id,
                     @RequestParam String paymentMethod) {
    emiService.payEmi(id, paymentMethod);
    return "redirect:/emi";
}

}
