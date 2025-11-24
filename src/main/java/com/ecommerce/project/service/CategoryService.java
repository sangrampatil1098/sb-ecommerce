package com.ecommerce.project.service;

import com.ecommerce.project.dto.CategoryRequestDTO;
import com.ecommerce.project.dto.CategoryResponseDTO;
import com.ecommerce.project.model.Category;
import org.springframework.stereotype.Service;

import java.util.List;

public interface CategoryService {

    public CategoryResponseDTO getCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    public CategoryRequestDTO addCategory(CategoryRequestDTO categoryDTO);

    public CategoryRequestDTO deleteCategory(long categoryId);
    
    public CategoryRequestDTO updateCategory(CategoryRequestDTO categoryRequestDTO, long categoryId);
}
