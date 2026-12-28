package com.gestion.eventos.api.service;

import com.gestion.eventos.api.domain.Category;
import com.gestion.eventos.api.exception.ResourceNotFoundException;
import com.gestion.eventos.api.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category(1L, "Conferencia", "Eventos tecnológicos");
    }

    @Test
    void findAllReturnsCategories() {
        when(categoryRepository.findAll()).thenReturn(List.of(category));

        List<Category> result = categoryService.findAll();

        assertEquals(List.of(category), result);
        verify(categoryRepository).findAll();
    }

    @Test
    void findByIdReturnsCategoryWhenItExists() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertEquals(category, categoryService.findById(1L));
    }

    @Test
    void findByIdThrowsWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.findById(99L));
    }

    @Test
    void savePersistsCategory() {
        when(categoryRepository.save(category)).thenReturn(category);

        assertEquals(category, categoryService.save(category));
        verify(categoryRepository).save(category);
    }

    @Test
    void updateChangesExistingCategory() {
        Category changes = new Category(null, "Taller", "Sesiones prácticas");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(category)).thenReturn(category);

        Category result = categoryService.update(1L, changes);

        assertEquals("Taller", result.getName());
        assertEquals("Sesiones prácticas", result.getDescription());
        verify(categoryRepository).save(category);
    }

    @Test
    void updateThrowsWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.update(99L, new Category(null, "Taller", "Sesiones prácticas")));
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void deleteRemovesExistingCategory() {
        when(categoryRepository.existsById(1L)).thenReturn(true);

        categoryService.deleteById(1L);

        verify(categoryRepository).deleteById(1L);
    }

    @Test
    void deleteThrowsWhenCategoryDoesNotExist() {
        when(categoryRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> categoryService.deleteById(99L));
        verify(categoryRepository, never()).deleteById(anyLong());
    }
}
