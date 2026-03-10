package com.example.webapp.repository;

import com.example.webapp.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.webapp.model.BankAccount;

import java.math.BigDecimal;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * একটি নির্দিষ্ট অ্যাকাউন্টের জন্য মোট নিট লেনদেনের পরিমাণ (জমা - উত্তোলন) গণনা করে।
     */
    @Query("SELECT COALESCE(SUM(CASE WHEN t.type = 'DEPOSIT' THEN t.amount ELSE -t.amount END), 0) " +
           "FROM Transaction t WHERE t.account.id = :accountId") // <--- t.bankAccount.id পরিবর্তন করে t.account.id করা হয়েছে
    BigDecimal calculateNetTransactionAmount(@Param("accountId") Long accountId);
	
	Transaction findTopByAccountOrderByTransactionDateDesc(BankAccount account);
}