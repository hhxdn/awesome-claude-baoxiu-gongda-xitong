package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.entity.Notification;
import com.repair.service.NotificationService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public ApiResponse<IPage<Notification>> getNotifications(
            @RequestParam Long userId,
            @RequestParam(required = false) Boolean unreadOnly,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ApiResponse.success(notificationService.getNotifications(userId, unreadOnly, pageNum, pageSize));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount(@RequestParam Long userId) {
        return ApiResponse.success(notificationService.getUnreadCount(userId));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ApiResponse.success(null);
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> markAllAsRead(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        notificationService.markAllAsRead(userId);
        return ApiResponse.success(null);
    }

    @GetMapping("/preferences")
    public ApiResponse<Map<String, Object>> getPreferences(@RequestParam Long userId) {
        return ApiResponse.success(notificationService.getPreferences(userId));
    }

    @PutMapping("/preferences")
    public ApiResponse<Void> updatePreferences(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        @SuppressWarnings("unchecked")
        Map<String, Object> preferences = (Map<String, Object>) body.get("preferences");
        notificationService.updatePreferences(userId, preferences);
        return ApiResponse.success(null);
    }
}
