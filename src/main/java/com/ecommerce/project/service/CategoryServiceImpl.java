package com.ecommerce.project.service;
import com.ecommerce.project.dto.CategoryRequestDTO;
import com.ecommerce.project.dto.CategoryResponseDTO;
import com.ecommerce.project.exception.CustomExceptions.APIException;
import com.ecommerce.project.exception.CustomExceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.repository.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modalMapper;

    @Override
    public CategoryResponseDTO getCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);

        Page<Category> categoryPage = categoryRepository.findAll(pageDetails);
        List<Category> categories = categoryPage.getContent();
        if(categories.isEmpty()){
            throw new APIException("No categories created till now");
        }
        List<CategoryRequestDTO> categoriesDTOs = categories.stream().map(category -> modalMapper.map(category, CategoryRequestDTO.class)).collect(Collectors.toList());
        CategoryResponseDTO categoryResponseDTO = new CategoryResponseDTO();
        categoryResponseDTO.setContent(categoriesDTOs);
        categoryResponseDTO.setPageNumber(categoryPage.getNumber());
        categoryResponseDTO.setPageSize(categoryPage.getSize());
        categoryResponseDTO.setTotalElements(categoryPage.getTotalElements());
        categoryResponseDTO.setTotalPages(categoryPage.getTotalPages());
        categoryResponseDTO.setLastPage(categoryPage.isLast());
        return categoryResponseDTO;
    }

    @Override
    public CategoryRequestDTO addCategory(CategoryRequestDTO categoryRequestDTO) {
        Category category = modalMapper.map(categoryRequestDTO, Category.class);
        Category category1 = categoryRepository.findByCategoryName(category.getCategoryName());
        if(category1 != null){
            throw new APIException("Category with "+ category1.getCategoryName() + " already existst");
        }
        Category savedCategory = categoryRepository.save(category);
        CategoryRequestDTO savedCategoryDTO = modalMapper.map(savedCategory, CategoryRequestDTO.class);
        return savedCategoryDTO;
    }

    @Override
    public CategoryRequestDTO deleteCategory(long categoryId) {
        Optional<Category> category = categoryRepository.findById(categoryId);
        if(category.isPresent()){
            categoryRepository.delete(category.get());
            return modalMapper.map(category, CategoryRequestDTO.class);
        }else{
            throw new ResourceNotFoundException("Category","categoryId", categoryId);
        }
    }

    @Override
    public CategoryRequestDTO updateCategory(CategoryRequestDTO categoryRequestDTO, long categoryId) {

        Category category = modalMapper.map(categoryRequestDTO, Category.class);
        Optional<Category> existingCategory = categoryRepository.findById(categoryId);
        if(existingCategory.isPresent()){
            category.setCategoryId(categoryId);
            Category category1 = categoryRepository.save(category);
            CategoryRequestDTO savedCategory = modalMapper.map(category1, CategoryRequestDTO.class);
            return  savedCategory;
        }else{
            throw new ResourceNotFoundException("Category","categoryId", categoryId);
        }
    }
}
