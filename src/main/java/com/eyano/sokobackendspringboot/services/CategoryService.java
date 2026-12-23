package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.CategoryDto;
import com.eyano.sokobackendspringboot.dto.CategoryTypeDto;
import com.eyano.sokobackendspringboot.entities.Category;
import com.eyano.sokobackendspringboot.entities.CategoryType;
import com.eyano.sokobackendspringboot.exceptions.ResourceNotFoundException;
import com.eyano.sokobackendspringboot.repositories.CategoryRepository;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    public Category getCategory(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    public Category createCategory(CategoryDto categoryDto) {
        Category category = mapToEntity(categoryDto);
        return categoryRepository.save(category);
    }

    private Category mapToEntity(CategoryDto categoryDto) {
        Category category = Category.builder()
                .code(categoryDto.getCode())
                .name(categoryDto.getName())
                .description(categoryDto.getDescription())
                .build();
        if (categoryDto.getCategoryTypeList() != null) {
            List<CategoryType> categoryTypes = mapToCategoryTypesList(categoryDto.getCategoryTypeList(), category);
            category.setCategoryTypes(categoryTypes);
        }
        return category;
    }

    private List<CategoryType> mapToCategoryTypesList(List<CategoryTypeDto> categoryTypeList, Category category) {
        return categoryTypeList.stream().map(categoryTypeDto -> {
            CategoryType categoryType = new CategoryType();
            categoryType.setCode(categoryTypeDto.getCode());
            categoryType.setName(categoryTypeDto.getName());
            categoryType.setDescription(categoryTypeDto.getDescription());
            categoryType.setCategory(category);
            return categoryType;
        }).collect(Collectors.toList());
    }

    public List<Category> getAllCategory() {
        return categoryRepository.findAll();
    }

    public Category updateCategory(CategoryDto categoryDto, UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categorie non Disponible id: " + categoryId));
        category.setName(categoryDto.getName());
        category.setCode(categoryDto.getCode());
        category.setDescription(categoryDto.getDescription());
        if (categoryDto.getCategoryTypeList() != null) {
            List<CategoryType> list = mapToCategoryTypesList(categoryDto.getCategoryTypeList(), category);
            category.setCategoryTypes(list);
        }
        return categoryRepository.save(category);
    }

    public void deleteCategory(UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categorie non Disponible id: " + categoryId));
        if (productRepository.existsByCategoryId(categoryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Catégorie utilisée par des produits, suppression impossible");
        }
        categoryRepository.deleteById(categoryId);
    }
}