package com.example.webapp.config;

import com.example.webapp.model.Category;
import com.example.webapp.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;

@Component
public class CategorySeeder {

    @Autowired
    private CategoryRepository categoryRepository;

    @PostConstruct
    public void seedCategories() {
        if (categoryRepository.count() == 0) {
            List<Category> defaultCats = Arrays.asList(
                    new Category(null, "Food"),
                    new Category(null, "Transport"),
                    new Category(null, "Bills"),
                    new Category(null, "Others")
            );
            categoryRepository.saveAll(defaultCats);
            System.out.println("Default Categories Added.");
        }
    }
}
