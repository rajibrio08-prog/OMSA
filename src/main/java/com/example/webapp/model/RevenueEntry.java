package com.example.webapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * রাজস্বের (Revenue) তথ্য সংরক্ষণ করার জন্য মডেল।
 */
@Entity
@Table(name = "revenue_entries")
public class RevenueEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_name", nullable = false)
    private String productName; // পণ্যের নাম

    @Column(name = "revenue_amount", nullable = false, precision = 38, scale = 2)
    private BigDecimal revenueAmount; // রাজস্বের পরিমাণ

    @Column(name = "sale_date", nullable = false)
    private LocalDate saleDate; // বিক্রয়ের তারিখ (মাসভিত্তিক বিশ্লেষণের জন্য)

    // Default Constructor
    public RevenueEntry() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public BigDecimal getRevenueAmount() { return revenueAmount; }
    public void setRevenueAmount(BigDecimal revenueAmount) { this.revenueAmount = revenueAmount; }
    
    public LocalDate getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDate saleDate) { this.saleDate = saleDate; }
}