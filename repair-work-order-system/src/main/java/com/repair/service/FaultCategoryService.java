package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.dto.FaultCategoryDTO;
import com.repair.entity.FaultCategory;
import com.repair.entity.WorkOrder;
import com.repair.exception.BusinessException;
import com.repair.mapper.FaultCategoryMapper;
import com.repair.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class FaultCategoryService {

    @Autowired
    private FaultCategoryMapper faultCategoryMapper;

    @Autowired
    private WorkOrderMapper workOrderMapper;

    public FaultCategoryDTO createCategory(FaultCategoryDTO dto) {
        FaultCategory category = FaultCategory.builder()
                .name(dto.getName())
            .parentId(dto.getParentId())
            .description(dto.getDescription())
             .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
          .status(1)
         .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .deleted(0)
                .build();

        faultCategoryMapper.insert(category);
        dto.setId(category.getId());
        return dto;
    }
    public FaultCategoryDTO updateCategory(FaultCategoryDTO dto) {
        FaultCategory category = faultCategoryMapper.selectById(dto.getId());
        if (category == null) {
            throw new BusinessException("Category not found");
        }

        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setSortOrder(dto.getSortOrder());
        category.setUpdatedAt(LocalDateTime.now());
        faultCategoryMapper.updateById(category);

        return dto;
    }

    public void deleteCategory(Long id) {
        FaultCategory category = faultCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("Category not found");
        }

        List<FaultCategory> subCategories = faultCategoryMapper.selectList(new QueryWrapper<FaultCategory>()
              .eq("parent_id", id)
             .eq("deleted", 0));
        if (!subCategories.isEmpty()) {
            throw new BusinessException("Cannot delete category with subcategories");
        }

        long workOrderCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
              .eq("fault_category_id", id)
                .eq("deleted", 0));
        if (workOrderCount > 0) {
            throw new BusinessException("Cannot delete category with associated work orders");
        }

        category.setDeleted(1);
        faultCategoryMapper.updateById(category);
    }

    public FaultCategoryDTO getCategory(Long id) {
        FaultCategory category = faultCategoryMapper.selectById(id);
        if (category == null) {
          throw new BusinessException("Category not found");
        }

        return FaultCategoryDTO.builder()
              .id(category.getId())
                .name(category.getName())
             .parentId(category.getParentId())
              .description(category.getDescription())
            .sortOrder(category.getSortOrder())
                .status(category.getStatus())
             .build();
    }

    public List<FaultCategory> getCategoryTree() {
        return faultCategoryMapper.selectList(new QueryWrapper<FaultCategory>()
            .eq("deleted", 0)
                .orderByAsc("sort_order"));
    }

    public void enableCategory(Long id) {
        FaultCategory category = faultCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("Category not found");
        }

        category.setStatus(1);
        faultCategoryMapper.updateById(category);
    }

    public void disableCategory(Long id) {
        FaultCategory category = faultCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("Category not found");
        }

        category.setStatus(0);
        faultCategoryMapper.updateById(category);
    }
}
