package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.entity.FaultCategory;
import com.repair.service.FaultCategoryService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/fault-categories")
public class FaultCategoryController {

    @Autowired
    private FaultCategoryService faultCategoryService;

    @GetMapping
    public ApiResponse<List<FaultCategory>> getCategoryTree() {
        return ApiResponse.success(faultCategoryService.getCategoryTree());
    }

    @PostMapping
    public ApiResponse<FaultCategory> createCategory(@RequestBody FaultCategory category) {
        return ApiResponse.success(faultCategoryService.createCategory(category));
    }

    @PutMapping("/{id}")
    public ApiResponse<FaultCategory> updateCategory(@PathVariable Long id, @RequestBody FaultCategory category) {
        category.setId(id);
        return ApiResponse.success(faultCategoryService.updateCategory(category));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        faultCategoryService.deleteCategory(id);
        return ApiResponse.success(null);
    }

    @PutMapping("/{id}/toggle")
    public ApiResponse<Void> toggleCategory(@PathVariable Long id) {
        faultCategoryService.toggleCategory(id);
        return ApiResponse.success(null);
    }

    @PutMapping("/sort")
    public ApiResponse<Void> updateSortOrder(@RequestBody List<Map<String, Object>> sortList) {
        faultCategoryService.updateSortOrder(sortList);
        return ApiResponse.success(null);
    }

    @GetMapping("/templates")
    public ApiResponse<List<Map<String, Object>>> getTemplates() {
        return ApiResponse.success(faultCategoryService.getTemplates());
    }

    @PostMapping("/templates/{templateId}/apply")
    public ApiResponse<Void> applyTemplate(@PathVariable String templateId) {
        faultCategoryService.applyTemplate(templateId);
        return ApiResponse.success(null);
    }
}
