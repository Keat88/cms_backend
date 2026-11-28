package com.connectly.modules.category.mapper;

import com.connectly.modules.category.dto.response.CategoryResponse;
import com.connectly.modules.category.entity.Category;

public final class CategoryMapper {
    private CategoryMapper() {}

    public static CategoryResponse toResponse(Category category) {
        CategoryResponse dto = new CategoryResponse();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setCreatedAt(category.getCreatedAt());
        dto.setUpdatedAt(category.getUpdatedAt());
        return dto;
    }
}
