package com.example.webapp.service;

import com.example.webapp.model.RevenueEntry;
import com.example.webapp.repository.RevenueEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

@Service
public class RevenueService {

    @Autowired
    private RevenueEntryRepository revenueEntryRepository;

    public RevenueEntry saveRevenueEntry(RevenueEntry entry) {
        return revenueEntryRepository.save(entry);
    }

    // পণ্য-ভিত্তিক রাজস্বের ডেটা স্ট্রাকচার
    public static class ProductRevenue {
        public String productName;
        public BigDecimal totalRevenue;
        
        public ProductRevenue(String productName, BigDecimal totalRevenue) {
            this.productName = productName;
            this.totalRevenue = totalRevenue;
        }
    }

    /**
     * ডাটাবেস থেকে পণ্য-ভিত্তিক মোট রাজস্বের সারাংশ নিয়ে আসে।
     */
    public List<ProductRevenue> getProductRevenueSummary() {
        List<Object[]> results = revenueEntryRepository.findProductRevenueSummary();
        List<ProductRevenue> summary = new ArrayList<>();
        for (Object[] result : results) {
            summary.add(new ProductRevenue((String) result[0], (BigDecimal) result[1]));
        }
        return summary;
    }

    // মাস-ভিত্তিক রাজস্বের ডেটা স্ট্রাকচার
    public static class MonthlyRevenue {
        public String monthYear; // যেমন: "Jan 2025"
        public BigDecimal totalRevenue;

        public MonthlyRevenue(String monthYear, BigDecimal totalRevenue) {
            this.monthYear = monthYear;
            this.totalRevenue = totalRevenue;
        }
    }

    /**
     * ডাটাবেস থেকে মাস-ভিত্তিক মোট রাজস্বের সারাংশ নিয়ে আসে।
     */
    public List<MonthlyRevenue> getMonthlyRevenueSummary() {
        List<Object[]> results = revenueEntryRepository.findMonthlyRevenueSummary();
        List<MonthlyRevenue> summary = new ArrayList<>();
        
        // মাসগুলোর নাম তৈরি করা
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        for (Object[] result : results) {
            int year = (Integer) result[0];
            int month = (Integer) result[1]; // 1-12
            BigDecimal totalRevenue = (BigDecimal) result[2];
            
            // মাস এবং বছর ফরম্যাট করা
            String monthYear = monthNames[month - 1] + " " + year;
            summary.add(new MonthlyRevenue(monthYear, totalRevenue));
        }
        return summary;
    }
}