package com.example.webapp.dto;

import java.time.LocalDate;
import java.math.BigDecimal; // BigDecimal-এর জন্য ইমপোর্ট 
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ExpenseDto {

    // খরচের পরিমাণ, BigDecimal ব্যবহার করা হয়েছে নির্ভুলতার জন্য
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount; 

    // পূর্বের account_id, যদি এটি এখনও প্রয়োজন হয়
   @NotNull(message = "Expense Category ID is required") // বা অন্য উপযুক্ত মেসেজ
   private Long accountId; 

    // ✅ Bank Account ID ইনপুট হিসেবে গ্রহণ করা (আপনার মূল সমস্যার সমাধান)
    @NotNull(message = "Bank Account ID is required")
    private Long bankAccountId; 

    @NotNull(message = "Expense Date is required")
    private LocalDate expenseDate;

    @NotBlank(message = "Expense Name is required")
    private String name;

    private String remark;

    // --- Constructor (ঐচ্ছিক) ---
    public ExpenseDto() {}

    // --- Getters and Setters ---
    
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getBankAccountId() {
        return bankAccountId;
    }

    public void setBankAccountId(Long bankAccountId) {
        this.bankAccountId = bankAccountId;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}