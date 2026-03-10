package com.example.webapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "emi")
public class EMI {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String loanType;
    private String loanName;

    @Column(precision = 10, scale = 2)
    private BigDecimal emiAmount;

    private LocalDate currentEmiDate;

    // New: EMI end date
    private LocalDate emiEndDate;

    private String currentStatus; // e.g., Pending, Paid
    private String color; // RED, YELLOW, GREEN

    private LocalDate lastEmiPaidDate;
    private String lastEmiStatus; // e.g., SUCCESS, FAILED

    // New: payment method/source used for last EMI
    private String lastEmiPaymentMethod;

    // getters & setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLoanType() { return loanType; }
    public void setLoanType(String loanType) { this.loanType = loanType; }

    public String getLoanName() { return loanName; }
    public void setLoanName(String loanName) { this.loanName = loanName; }

    public BigDecimal getEmiAmount() { return emiAmount; }
    public void setEmiAmount(BigDecimal emiAmount) { this.emiAmount = emiAmount; }

    public LocalDate getCurrentEmiDate() { return currentEmiDate; }
    public void setCurrentEmiDate(LocalDate currentEmiDate) { this.currentEmiDate = currentEmiDate; }

    public LocalDate getEmiEndDate() { return emiEndDate; }
    public void setEmiEndDate(LocalDate emiEndDate) { this.emiEndDate = emiEndDate; }

    public String getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(String currentStatus) { this.currentStatus = currentStatus; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public LocalDate getLastEmiPaidDate() { return lastEmiPaidDate; }
    public void setLastEmiPaidDate(LocalDate lastEmiPaidDate) { this.lastEmiPaidDate = lastEmiPaidDate; }

    public String getLastEmiStatus() { return lastEmiStatus; }
    public void setLastEmiStatus(String lastEmiStatus) { this.lastEmiStatus = lastEmiStatus; }

    public String getLastEmiPaymentMethod() { return lastEmiPaymentMethod; }
    public void setLastEmiPaymentMethod(String lastEmiPaymentMethod) { this.lastEmiPaymentMethod = lastEmiPaymentMethod; }
}
