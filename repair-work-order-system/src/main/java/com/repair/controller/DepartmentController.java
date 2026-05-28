package com.repair.controller;

import com.repair.dto.DepartmentDTO;
import com.repair.entity.Department;
import com.repair.service.DepartmentService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @PostMapping
    public ApiResponse<DepartmentDTO> createDepartment(@RequestBody DepartmentDTO dto) {
        return ApiResponse.success(departmentService.createDepartment(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<DepartmentDTO> updateDepartment(@PathVariable Long id, @RequestBody DepartmentDTO dto) {
        dto.setId(id);
        return ApiResponse.success(departmentService.updateDepartment(dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/{id}")
    public ApiResponse<DepartmentDTO> getDepartment(@PathVariable Long id) {
     return ApiResponse.success(departmentService.getDepartment(id));
    }

    @GetMapping("/tree")
    public ApiResponse<List<Department>> getDepartmentTree() {
        return ApiResponse.success(departmentService.getDepartmentTree());
    }
}
