package com.example.webapp.repository;

import com.example.webapp.model.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    // শুধুমাত্র প্রাথমিক CRUD অপারেশনগুলির জন্য JpaRepository যথেষ্ট
}