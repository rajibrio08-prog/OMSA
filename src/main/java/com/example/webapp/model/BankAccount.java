package com.example.webapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "bank_accounts")
public class BankAccount {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_name", nullable = false, unique = true)
    private String accountName;

    @Column(name = "opening_balance", nullable = false, precision = 38, scale = 2)
    private BigDecimal openingBalance;
    
    // ✅ NEW FIX: বর্তমান ব্যালেন্স ট্র্যাক করার জন্য balance ফিল্ড যোগ করা হলো
    // এটি BankService বা ExpenseService দ্বারা আপডেট হবে
    @Column(nullable = false, precision = 38, scale = 2) 
    private BigDecimal balance; 

    // Default Constructor
    public BankAccount() {}

    // Constructor
    public BankAccount(String accountName, BigDecimal openingBalance) {
        this.accountName = accountName;
        this.openingBalance = openingBalance;
        this.balance = openingBalance; // নতুন অ্যাকাউন্ট তৈরি হলে ব্যালেন্স ওপেনিং ব্যালেন্সের সমান হবে
    }

    // --- Getters and Setters ---
    
    // আপনার দেওয়া স্নিপেট থেকে:
	public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    // ... অন্যান্য Getter/Setter যেমন ছিল তেমনই থাকবে ...
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }
    
    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }
    
}