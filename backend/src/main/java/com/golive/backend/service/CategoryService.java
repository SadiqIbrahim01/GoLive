package com.golive.backend.service;

import com.golive.backend.domain.stream.Category;
import com.golive.backend.dto.response.CategoryResponse;
import com.golive.backend.exception.CategoryNotFoundException;
import com.golive.backend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::fromCategory)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found"));
        return CategoryResponse.fromCategory(category);
    }

    @Transactional(readOnly = true)
    public Category findCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found"));
    }

    @Transactional
    public void incrementStreamCount(Long categoryId) {
        Category category = findCategoryById(categoryId);
        category.setStreamCount(category.getStreamCount() + 1);
        categoryRepository.save(category);
    }

    @Transactional
    public void decrementStreamCount(Long categoryId) {
        Category category = findCategoryById(categoryId);
        if (category.getStreamCount() > 0) {
            category.setStreamCount(category.getStreamCount() - 1);
            categoryRepository.save(category);
        }
    }
}