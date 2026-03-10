package com.example.webapp.service;

import com.example.webapp.model.Category;
import com.example.webapp.repository.CategoryRepository; // ✅ ADDED: Repository ইমপোর্ট করা হলো
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
// import java.util.ArrayList; // ❌ REMOVED: ডামি ডেটার জন্য এটি আর প্রয়োজন নেই

@Service
public class CategoryService {
    
    // ✅ MODIFIED: Repository ইনজেকশন করা হলো
    @Autowired
    private CategoryRepository categoryRepository;
    
    /**
     * ডেটাবেস থেকে সমস্ত ক্যাটাগরির তালিকা নিয়ে আসে।
     */
    public List<Category> findAll() {
        // ✅ MODIFIED: ডামি ডেটার পরিবর্তে Repository মেথড ব্যবহার করে ডেটাবেস থেকে ডেটা আনা হলো
        return categoryRepository.findAll(); 
    }
}