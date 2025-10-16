package com.suraj.moneymanagersystem.service;

import com.suraj.moneymanagersystem.dto.CategoryDTO;
import com.suraj.moneymanagersystem.entity.CategoryEntity;
import com.suraj.moneymanagersystem.entity.ProfileEntity;
import com.suraj.moneymanagersystem.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;

    // ✅ Save category for logged-in user
    public CategoryDTO saveCategory(CategoryDTO categoryDTO) {
        ProfileEntity profile = profileService.getCurrentProfile();

        if (categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profile.getId())) {
            throw new RuntimeException("Category with this name already exists!");
        }

        CategoryEntity newCategory = toEntity(categoryDTO, profile);
        newCategory = categoryRepository.save(newCategory);
        return toDTO(newCategory);
    }

    // ✅ Get all categories for logged-in user
    public List<CategoryDTO> getCategoryForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<CategoryEntity> categories = categoryRepository.findByProfileId(profile.getId());
        return categories.stream().map(this::toDTO).toList();
    }

    // ✅ Get categories by type (income/expense)
    public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String type) {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<CategoryEntity> entities = categoryRepository.findByTypeAndProfileId(type, profile.getId());
        return entities.stream().map(this::toDTO).toList();
    }

    // ✅ Update a category
    public CategoryDTO updateCategory(Long categoryId, CategoryDTO dto) {
        ProfileEntity profile = profileService.getCurrentProfile();

        CategoryEntity existingCategory = categoryRepository.findByIdAndProfileId(categoryId, profile.getId())
                .orElseThrow(() -> new RuntimeException("Category not found or not accessible"));

        existingCategory.setName(dto.getName());
        existingCategory.setIcon(dto.getIcon());
        existingCategory.setType(dto.getType());

        CategoryEntity updated = categoryRepository.save(existingCategory);
        return toDTO(updated);
    }

    // 🔧 Mapper methods
    private CategoryEntity toEntity(CategoryDTO dto, ProfileEntity profile) {
        return CategoryEntity.builder()
                .name(dto.getName())
                .icon(dto.getIcon())
                .type(dto.getType())
                .profile(profile)
                .build();
    }

    private CategoryDTO toDTO(CategoryEntity entity) {
        return CategoryDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .icon(entity.getIcon())
                .type(entity.getType())
                .profileId(entity.getProfile() != null ? entity.getProfile().getId() : null)
                .createdAt(entity.getCreateAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }


}
