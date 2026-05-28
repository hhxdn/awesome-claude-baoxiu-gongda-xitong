package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.dto.DepartmentDTO;
import com.repair.entity.Department;
import com.repair.entity.User;
import com.repair.exception.BusinessException;
import com.repair.mapper.DepartmentMapper;
import com.repair.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class DepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    @Autowired
    private UserMapper userMapper;

    public DepartmentDTO createDepartment(DepartmentDTO dto) {
        Department department = Department.builder()
                .name(dto.getName())
                .parentId(dto.getParentId())
                .description(dto.getDescription())
            .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
           .status(1)
              .createdAt(LocalDateTime.now())
              .updatedAt(LocalDateTime.now())
                .deleted(0)
          .build();

        departmentMapper.insert(department);
        dto.setId(department.getId());
        return dto;
    }

    public DepartmentDTO updateDepartment(DepartmentDTO dto) {
        Department department = departmentMapper.selectById(dto.getId());
        if (department == null) {
            throw new BusinessException("Department not found");
      }

        department.setName(dto.getName());
        department.setDescription(dto.getDescription());
        department.setSortOrder(dto.getSortOrder());
      department.setUpdatedAt(LocalDateTime.now());

        departmentMapper.updateById(department);
        return dto;
    }

    public void deleteDepartment(Long id) {
        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException("Department not found");
        }

        List<Department> subDepartments = departmentMapper.selectList(new QueryWrapper<Department>()
                .eq("parent_id", id)
          .eq("deleted", 0));
        if (!subDepartments.isEmpty()) {
            throw new BusinessException("Cannot delete department with sub-departments");
        }

        List<User> users = userMapper.selectList(new QueryWrapper<User>()
                .eq("department_id", id)
              .eq("deleted", 0));
     if (!users.isEmpty()) {
            throw new BusinessException("Cannot delete department with assigned users");
        }

        department.setDeleted(1);
     departmentMapper.updateById(department);
    }

    public DepartmentDTO getDepartment(Long id) {
        Department department = departmentMapper.selectById(id);
     if (department == null) {
            throw new BusinessException("Department not found");
        }

        return DepartmentDTO.builder()
                .id(department.getId())
                .name(department.getName())
            .parentId(department.getParentId())
           .description(department.getDescription())
          .sortOrder(department.getSortOrder())
                .status(department.getStatus())
                .build();
    }

    public List<Department> getDepartmentTree() {
        return departmentMapper.selectList(new QueryWrapper<Department>()
                .eq("deleted", 0)
                .orderByAsc("sort_order"));
    }
}
