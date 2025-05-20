package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.CategoryDto;
import com.eyano.sokobackendspringboot.dto.CategoryTypeDto;
import com.eyano.sokobackendspringboot.entities.Category;
import com.eyano.sokobackendspringboot.entities.CategoryType;
import com.eyano.sokobackendspringboot.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    @Autowired
    private CategoryRepository categoryRepository;
    public Category getCategory (UUID categoryId){
        Optional<Category> category = categoryRepository.findById(categoryId);
        return category.orElse(null);
    }

    public Category createCategory(CategoryDto categoryDto){
        Category category= mapToEntity(categoryDto);
        return categoryRepository.save(category);
    }
    private Category mapToEntity(CategoryDto categoryDto){
        Category category = Category.builder()
                .code(categoryDto.getCode())
                .name(categoryDto.getName())
                .description(categoryDto.getDescription())
                .categoryTypes(mapToCategoryTypesList(categoryDto.getCategoryTypeList()))
                .build();
        return category;
    }

    private List<CategoryType> mapToCategoryTypesList(List<CategoryTypeDto> categoryTypeList) {
        return categoryTypeList.stream().map(categoryTypeDto ->
                {   CategoryType categoryType= new CategoryType();
                    categoryType.setCode(categoryTypeDto.getCode());
                    categoryType.setName(categoryTypeDto.getName());
                    categoryType.setDescription(categoryTypeDto.getDescription());
                    return categoryType;})
                .collect(Collectors.toList());
    }
}
