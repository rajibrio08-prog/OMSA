package com.example.webapp.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal; 

@Entity
@Table(name = "expenses")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ খরচের পরিমাণ
    @Column(nullable = false, precision = 10, scale = 2) 
    private BigDecimal amount; 

    // ✅ Category ID (খরচ কোন অ্যাকাউন্টিং ক্যাটাগরিতে পড়ছে)
    private Long accountId; 

    // ✅ কোন BankAccount থেকে টাকা খরচ হলো
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id", nullable = false) 
    private BankAccount bankAccount; 

    @Column(name = "expense_date")
    private LocalDate expenseDate;

    private String name;

    private String remark;

    // --- Constructor ---
    public Expense() {}

    // --- Getters and Setters ---
    
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public BankAccount getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(BankAccount bankAccount) {
        this.bankAccount = bankAccount;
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