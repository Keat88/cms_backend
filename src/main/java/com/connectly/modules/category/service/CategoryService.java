package com.connectly.modules.category.service;

import java.util.List;

import com.connectly.modules.category.dto.request.CategoryRequest;
import com.connectly.modules.category.dto.response.CategoryResponse;

public interface CategoryService {
    CategoryResponse create(String email, CategoryRequest request);
    List<CategoryResponse> getMyCategories(String email);
    CategoryResponse getById(String email, Long id);
    CategoryResponse update(String email, Long id, CategoryRequest request);
    void delete(String email, Long id);
}
