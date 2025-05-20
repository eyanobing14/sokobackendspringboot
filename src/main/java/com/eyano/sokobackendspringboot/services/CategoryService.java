package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.CategoryDto;
import com.eyano.sokobackendspringboot.dto.CategoryTypeDto;
import com.eyano.sokobackendspringboot.entities.Category;
import com.eyano.sokobackendspringboot.entities.CategoryType;
import com.eyano.sokobackendspringboot.exceptions.ResourceNotFoundException;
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
                .build();
        if (null != categoryDto.getCategoryTypeList()){
            List<CategoryType> categoryTypes = mapToCategoryTypesList(categoryDto.getCategoryTypeList(),category);
            category.setCategoryTypes(categoryTypes);
        }

        return category;
    }

    private List<CategoryType> mapToCategoryTypesList(List<CategoryTypeDto> categoryTypeList, Category category) {
        return categoryTypeList.stream().map(categoryTypeDto ->
                {   CategoryType categoryType= new CategoryType();
                    categoryType.setCode(categoryTypeDto.getCode());
                    categoryType.setName(categoryTypeDto.getName());
                    categoryType.setDescription(categoryTypeDto.getDescription());
                    categoryType.setCategory(category);
                    return categoryType;})
                .collect(Collectors.toList());
    }

    public List<Category> getAllCategory() {
        return categoryRepository.findAll();
    }

    public Category updateCategory(CategoryDto categoryDto) {
        Category category = categoryRepository.findById(categoryDto.getId())
                .orElseThrow(()->new ResourceNotFoundException("Nous n'arrivons pas à trouver la categorie :"+categoryDto.getId()));
        if(null != categoryDto.getName()){
            category.setName(category.getName());
        }
        if(null != categoryDto.getCode()){
            category.setCode(category.getCode());
        }
        if(null != categoryDto.getDescription()){
            category.setDescription(category.getDescription());
        }
        if (categoryDto.getCategoryTypeList() != null){
            List<CategoryType>list = mapToCategoryTypesList(categoryDto.getCategoryTypeList(),category);
            category.setCategoryTypes(list);
        }


        return categoryRepository.save(category);
    }
}
