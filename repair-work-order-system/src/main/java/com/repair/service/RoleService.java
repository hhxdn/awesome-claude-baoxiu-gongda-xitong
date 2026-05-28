package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.dto.RoleDTO;
import com.repair.entity.Role;
import com.repair.entity.RolePermission;
import com.repair.exception.BusinessException;
import com.repair.mapper.RoleMapper;
import com.repair.mapper.RolePermissionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    public RoleDTO createRole(RoleDTO dto) {
        Role role = Role.builder()
           .name(dto.getName())
                .description(dto.getDescription())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
              .deleted(0)
            .build();

        roleMapper.insert(role);

        if (dto.getPermissionIds() != null && !dto.getPermissionIds().isEmpty()) {
            for (Long permissionId : dto.getPermissionIds()) {
                RolePermission rolePermission = RolePermission.builder()
               .roleId(role.getId())
           .permissionId(permissionId)
                    .createdAt(LocalDateTime.now())
                     .build();
                rolePermissionMapper.insert(rolePermission);
            }
        }

        dto.setId(role.getId());
        return dto;
    }

    public RoleDTO updateRole(RoleDTO dto) {
        Role role = roleMapper.selectById(dto.getId());
        if (role == null) {
            throw new BusinessException("Role not found");
        }

        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
        role.setUpdatedAt(LocalDateTime.now());
        roleMapper.updateById(role);

        return dto;
    }

    public void deleteRole(Long id) {
        Role role = roleMapper.selectById(id);
     if (role == null) {
            throw new BusinessException("Role not found");
        }

        role.setDeleted(1);
        roleMapper.updateById(role);

        rolePermissionMapper.delete(new QueryWrapper<RolePermission>()
                .eq("role_id", id));
    }

    public RoleDTO getRole(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
       throw new BusinessException("Role not found");
        }

        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(new QueryWrapper<RolePermission>()
             .eq("role_id", id));

        return RoleDTO.builder()
                .id(role.getId())
                .name(role.getName())
        .description(role.getDescription())
          .permissionIds(rolePermissions.stream().map(RolePermission::getPermissionId).collect(Collectors.toList()))
             .build();
    }

    public List<Role> listRoles() {
      return roleMapper.selectList(new QueryWrapper<Role>()
                .eq("deleted", 0));
    }

    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        Role role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException("Role not found");
        }

        rolePermissionMapper.delete(new QueryWrapper<RolePermission>()
                .eq("role_id", roleId));

        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
              RolePermission rolePermission = RolePermission.builder()
               .roleId(roleId)
                     .permissionId(permissionId)
                      .createdAt(LocalDateTime.now())
                    .build();
             rolePermissionMapper.insert(rolePermission);
            }
        }
    }
}
