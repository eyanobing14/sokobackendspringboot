package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.dto.CategoryDto;
import com.eyano.sokobackendspringboot.entities.Category;
import com.eyano.sokobackendspringboot.services.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryController categoryController;

    private Category category;
    private CategoryDto categoryDto;
    private UUID categoryId;

    @BeforeEach
    void setUp() {
        categoryId = UUID.randomUUID();
        category = new Category();
        category.setId(categoryId);
        category.setName("Catégorie de test");

        categoryDto = new CategoryDto();
        categoryDto.setName("Catégorie de test");

        System.out.println("Configuration du test pour ID : " + categoryId);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getCategoryById_shouldReturnCategory() {
        System.out.println("Exécution du test getCategoryById");
        when(categoryService.getCategory(categoryId)).thenReturn(category);
        ResponseEntity<Category> response = categoryController.getCategoryById(categoryId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(category, response.getBody());
        verify(categoryService, times(1)).getCategory(categoryId);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getAllCategories_shouldReturnCategoryList() {
        System.out.println("Exécution du test getAllCategories");
        List<Category> categories = Arrays.asList(category);
        when(categoryService.getAllCategory()).thenReturn(categories);
        ResponseEntity<List<Category>> response = categoryController.getAllCategories();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(categories, response.getBody());
        assertEquals(1, response.getBody().size());
        verify(categoryService, times(1)).getAllCategory();
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void createCategory_shouldReturnCreatedCategory() {
        System.out.println("Exécution du test createCategory");
        when(categoryService.createCategory(any(CategoryDto.class))).thenReturn(category);
        ResponseEntity<Category> response = categoryController.createCategory(categoryDto);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(category, response.getBody());
        verify(categoryService, times(1)).createCategory(any(CategoryDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void updateCategory_shouldReturnUpdatedCategory() {
        System.out.println("Exécution du test updateCategory");
        when(categoryService.updateCategory(any(CategoryDto.class), eq(categoryId))).thenReturn(category);
        ResponseEntity<Category> response = categoryController.updateCategory(categoryDto, categoryId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(category, response.getBody());
        verify(categoryService, times(1)).updateCategory(any(CategoryDto.class), eq(categoryId));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void deleteCategory_shouldReturnNoContent() {
        System.out.println("Exécution du test deleteCategory");
        doNothing().when(categoryService).deleteCategory(categoryId);
        ResponseEntity<Void> response = categoryController.deleteCategory(categoryId);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(categoryService, times(1)).deleteCategory(categoryId);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getCategoryById_shouldThrowExceptionForInvalidId() {
        System.out.println("Exécution du test getCategoryById avec ID invalide");
        when(categoryService.getCategory(categoryId)).thenThrow(new RuntimeException("Catégorie non trouvée"));
        assertThrows(RuntimeException.class, () -> categoryController.getCategoryById(categoryId));
        verify(categoryService, times(1)).getCategory(categoryId);
    }
}