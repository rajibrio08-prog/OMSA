package com.example.webapp.repository;

import com.example.webapp.model.EMI;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EMIRepository extends JpaRepository<EMI, Long> {
    // যদি ভবিষ্যতে কাস্টম query দরকার হয় তখন যোগ করবেন
}
