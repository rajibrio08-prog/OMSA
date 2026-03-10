package com.example.webapp.repository;

import com.example.webapp.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    // Spring Data JPA স্বয়ংক্রিয়ভাবে findAll() মেথডটি সরবরাহ করে।
    // ক্যাটাগরির নাম অনুসারে খোঁজা বা অন্য কোনো কাস্টম মেথড প্রয়োজন হলে এখানে যোগ করা যেতে পারে।
}