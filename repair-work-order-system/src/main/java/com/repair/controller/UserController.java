package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.UserDTO;
import com.repair.service.UserService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ApiResponse<UserDTO> createUser(@RequestBody UserDTO dto) {
        return ApiResponse.success(userService.createUser(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserDTO> updateUser(@PathVariable Long id, @RequestBody UserDTO dto) {
        dto.setId(id);
        return ApiResponse.success(userService.updateUser(dto));
    }

    @PutMapping("/{id}/deactivate")
    public ApiResponse<Void> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDTO> getUser(@PathVariable Long id) {
        return ApiResponse.success(userService.getUser(id));
    }

    @GetMapping
    public ApiResponse<IPage<UserDTO>> listUsers(
          @RequestParam(required = false) Long departmentId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ApiResponse.success(userService.listUsers(departmentId, pageNum, pageSize));
    }

    @PutMapping("/{id}/transfer-department")
    public ApiResponse<Void> transferDepartment(@PathVariable Long id, @RequestParam Long departmentId) {
        userService.transferDepartment(id, departmentId);
        return ApiResponse.success(null);
    }
}
