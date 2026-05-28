package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.dto.UserDTO;
import com.repair.entity.User;
import com.repair.entity.WorkOrder;
import com.repair.exception.BusinessException;
import com.repair.mapper.UserMapper;
import com.repair.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WorkOrderMapper workOrderMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserDTO createUser(UserDTO dto) {
        User existingUser = userMapper.selectOne(new QueryWrapper<User>()
         .eq("username", dto.getUsername())
          .eq("deleted", 0));

        if (existingUser != null) {
            throw new BusinessException("Username already exists");
        }

        User user = User.builder()
                .username(dto.getUsername())
              .password(passwordEncoder.encode("123456"))
                .realName(dto.getRealName())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .departmentId(dto.getDepartmentId())
                .roleId(dto.getRoleId())
                .status(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .deleted(0)
          .build();

        userMapper.insert(user);
        dto.setId(user.getId());
        return dto;
    }

    public UserDTO updateUser(UserDTO dto) {
        User user = userMapper.selectById(dto.getId());
      if (user == null) {
       throw new BusinessException("User not found");
        }
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setDepartmentId(dto.getDepartmentId());
        user.setRoleId(dto.getRoleId());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.updateById(user);
        return dto;
    }

    public void deactivateUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("User not found");
        }

        long activeWorkOrders = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
       .eq("assigned_user_id", id)
            .in("status", "pending_dispatch", "dispatched", "in_progress", "pending_acceptance")
        .eq("deleted", 0));

        if (activeWorkOrders > 0) {
            throw new BusinessException("Cannot deactivate user with active work orders");
        }

        user.setStatus(0);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public UserDTO getUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("User not found");
        }

        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
             .realName(user.getRealName())
            .phone(user.getPhone())
                .email(user.getEmail())
                .departmentId(user.getDepartmentId())
            .roleId(user.getRoleId())
                .status(user.getStatus())
                .build();
    }

    public IPage<UserDTO> listUsers(Long departmentId, Integer pageNum, Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
      QueryWrapper<User> wrapper = new QueryWrapper<User>()
          .eq("deleted", 0);

        if (departmentId != null) {
            wrapper.eq("department_id", departmentId);
        }

        IPage<User> userPage = userMapper.selectPage(page, wrapper);
        return userPage.convert(user -> UserDTO.builder()
             .id(user.getId())
                .username(user.getUsername())
         .realName(user.getRealName())
                .phone(user.getPhone())
                .email(user.getEmail())
           .departmentId(user.getDepartmentId())
                .roleId(user.getRoleId())
             .status(user.getStatus())
           .build());
    }

    public void transferDepartment(Long userId, Long departmentId) {
     User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("User not found");
        }

        user.setDepartmentId(departmentId);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }
}
