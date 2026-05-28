package com.repair.security;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.entity.Permission;
import com.repair.entity.Role;
import com.repair.entity.RolePermission;
import com.repair.entity.User;
import com.repair.exception.BusinessException;
import com.repair.mapper.PermissionMapper;
import com.repair.mapper.RoleMapper;
import com.repair.mapper.RolePermissionMapper;
import com.repair.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@Slf4j
@Aspect
@Component
public class PermissionCheckAspect {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        Long userId = (Long) request.getAttribute("userId");

      if (userId == null) {
            throw new BusinessException(401, "Unauthorized");
        }

        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == 0) {
            throw new BusinessException(401, "User not found or inactive");
        }

        Role role = roleMapper.selectById(user.getRoleId());
        if (role == null) {
       throw new BusinessException(403, "Forbidden");
        }

        Permission permission = permissionMapper.selectOne(new QueryWrapper<Permission>()
                .eq("code", requirePermission.value()));

        if (permission == null) {
            throw new BusinessException(403, "Permission not found");
        }

        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(new QueryWrapper<RolePermission>()
              .eq("role_id", role.getId())
                .eq("permission_id", permission.getId()));
        if (rolePermissions.isEmpty()) {
            throw new BusinessException(403, "Forbidden");
        }

        return joinPoint.proceed();
    }
}
