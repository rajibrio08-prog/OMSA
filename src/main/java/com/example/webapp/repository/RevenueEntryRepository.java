package com.example.webapp.repository;

import com.example.webapp.model.RevenueEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RevenueEntryRepository extends JpaRepository<RevenueEntry, Long> {

    /**
     * পণ্য-ভিত্তিক মোট রাজস্বের সারাংশ (Product-wise total revenue summary) নিয়ে আসে।
     * প্রতিটি পণ্যের মোট রাজস্ব descending অর্ডারে দেখাবে।
     * রেজাল্ট: Object[0]=productName (String), Object[1]=totalRevenue (BigDecimal)
     */
    @Query("SELECT r.productName, SUM(r.revenueAmount) FROM RevenueEntry r GROUP BY r.productName ORDER BY SUM(r.revenueAmount) DESC")
    List<Object[]> findProductRevenueSummary();
    
    /**
     * মাস-ভিত্তিক মোট রাজস্বের সারাংশ (Monthly total revenue summary) নিয়ে আসে।
     * রেজাল্ট: Object[0]=YEAR (Integer), Object[1]=MONTH (Integer, 1-12), Object[2]=totalRevenue (BigDecimal)
     */
    @Query("SELECT YEAR(r.saleDate), MONTH(r.saleDate), SUM(r.revenueAmount) FROM RevenueEntry r GROUP BY YEAR(r.saleDate), MONTH(r.saleDate) ORDER BY YEAR(r.saleDate) ASC, MONTH(r.saleDate) ASC")
    List<Object[]> findMonthlyRevenueSummary();
}