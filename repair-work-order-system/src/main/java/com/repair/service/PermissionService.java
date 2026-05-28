package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.dto.PermissionDTO;
import com.repair.entity.Permission;
import com.repair.exception.BusinessException;
import com.repair.mapper.PermissionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class PermissionService {

    @Autowired
    private PermissionMapper permissionMapper;

    public PermissionDTO createPermission(PermissionDTO dto) {
        Permission permission = Permission.builder()
                .name(dto.getName())
             .code(dto.getCode())
                .description(dto.getDescription())
          .resource(dto.getResource())
           .action(dto.getAction())
           .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
              .deleted(0)
                .build();

        permissionMapper.insert(permission);
        dto.setId(permission.getId());
        return dto;
    }

    public PermissionDTO updatePermission(PermissionDTO dto) {
        Permission permission = permissionMapper.selectById(dto.getId());
        if (permission == null) {
            throw new BusinessException("Permission not found");
      }

        permission.setName(dto.getName());
        permission.setDescription(dto.getDescription());
        permission.setResource(dto.getResource());
        permission.setAction(dto.getAction());
        permission.setUpdatedAt(LocalDateTime.now());
        permissionMapper.updateById(permission);

        return dto;
    }

    public void deletePermission(Long id) {
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException("Permission not found");
        }

        permission.setDeleted(1);
        permissionMapper.updateById(permission);
  }

    public PermissionDTO getPermission(Long id) {
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException("Permission not found");
        }

        return PermissionDTO.builder()
                .id(permission.getId())
                .name(permission.getName())
            .code(permission.getCode())
         .description(permission.getDescription())
                .resource(permission.getResource())
                .action(permission.getAction())
                .build();
    }

    public List<Permission> listPermissions() {
        return permissionMapper.selectList(new QueryWrapper<Permission>()
          .eq("deleted", 0));
    }
}
