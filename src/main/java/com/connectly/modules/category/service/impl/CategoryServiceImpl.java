package com.connectly.modules.category.service.impl;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connectly.common.enums.Role;
import com.connectly.common.exception.BadRequestException;
import com.connectly.common.exception.ResourceNotFoundException;
import com.connectly.modules.category.dto.request.CategoryRequest;
import com.connectly.modules.category.dto.response.CategoryResponse;
import com.connectly.modules.category.entity.Category;
import com.connectly.modules.category.mapper.CategoryMapper;
import com.connectly.modules.category.repository.CategoryRepository;
import com.connectly.modules.category.service.CategoryService;
import com.connectly.modules.user.entity.User;
import com.connectly.modules.user.repository.UserRepository;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Override
    public CategoryResponse create(String email, CategoryRequest request) {
        User current = currentUser(email);
        requireUser(current);
        String name = request.getName().trim();
        if (categoryRepository.existsByUserIdAndNameIgnoreCase(current.getId(), name)) {
            throw new BadRequestException("Category name already exists");
        }
        Category category = new Category();
        category.setUser(current);
        category.setName(name);
        category.setDescription(blankToNull(request.getDescription()));
        return CategoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getMyCategories(String email) {
        User current = currentUser(email);
        requireUser(current);
        return categoryRepository.findByUserId(current.getId()).stream().map(CategoryMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(String email, Long id) {
        User current = currentUser(email);
        requireUser(current);
        Category category = categoryRepository.findByIdAndUserId(id, current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return CategoryMapper.toResponse(category);
    }

    @Override
    public CategoryResponse update(String email, Long id, CategoryRequest request) {
        User current = currentUser(email);
        requireUser(current);
        Category category = categoryRepository.findByIdAndUserId(id, current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        String name = request.getName().trim();
        if (!category.getName().equalsIgnoreCase(name)
                && categoryRepository.existsByUserIdAndNameIgnoreCase(current.getId(), name)) {
            throw new BadRequestException("Category name already exists");
        }
        category.setName(name);
        category.setDescription(blankToNull(request.getDescription()));
        return CategoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    public void delete(String email, Long id) {
        User current = currentUser(email);
        requireUser(current);
        Category category = categoryRepository.findByIdAndUserId(id, current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        categoryRepository.delete(category); // junction rows removed by DB FK cascade
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void requireUser(User user) {
        if (user.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Admins do not manage personal categories");
        }
    }

    private String blankToNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
