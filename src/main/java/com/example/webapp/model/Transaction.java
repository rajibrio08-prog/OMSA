package com.example.webapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction {

    // **FIX: This definition is crucial for the database to return an ID value**
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; 

    // Relation with BankAccount (Foreign Key)
    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "account_id", nullable = false) 
    private BankAccount account;

    @Column(nullable = false, precision = 38, scale = 2)
    private BigDecimal amount;

    private String description;
    
    @Column(nullable = false)
    private String type; // e.g., "INITIAL", "DEBIT", "CREDIT"

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;
    
    // Default Constructor
    public Transaction() {
        // default date is helpful
        this.transactionDate = LocalDate.now(); 
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BankAccount getAccount() {
        return account;
    }

    public void setAccount(BankAccount account) {
        this.account = account;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }
}