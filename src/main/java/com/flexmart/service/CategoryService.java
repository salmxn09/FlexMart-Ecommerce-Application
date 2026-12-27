package com.flexmart.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.flexmart.entity.Categories;
import com.flexmart.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Categories createCategory(Categories category) {

        if (categoryRepository.existsByName(category.getName())) {
            throw new RuntimeException("Category already exists!");
        }

        category.setActive(true);

        return categoryRepository.save(category);
    }

    public List<Categories> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Categories updateCategory(Long id, Categories updatedCategory) {

        Categories category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found!"));

        category.setName(updatedCategory.getName());
        category.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {

        Categories category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found!"));

        categoryRepository.delete(category);
    }
}