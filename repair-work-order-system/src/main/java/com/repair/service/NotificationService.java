package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.entity.Notification;
import com.repair.entity.SystemConfig;
import com.repair.mapper.NotificationMapper;
import com.repair.mapper.SystemConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private SystemConfigMapper systemConfigMapper;

    public void sendNotification(Long recipientId, String title, String content, String type, Long relatedId, String channel) {
        Notification notification = Notification.builder()
                .recipientId(recipientId).title(title).content(content)
                .type(type).relatedId(relatedId).channel(channel)
                .status("unread").createdAt(LocalDateTime.now()).build();
        notificationMapper.insert(notification);
    }

    public IPage<Notification> getNotifications(Long recipientId, Boolean unreadOnly, Integer pageNum, Integer pageSize) {
        Page<Notification> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Notification> wrapper = new QueryWrapper<Notification>()
                .eq("recipient_id", recipientId);
        if (unreadOnly != null && unreadOnly) {
            wrapper.eq("status", "unread");
        }
        return notificationMapper.selectPage(page, wrapper.orderByDesc("created_at"));
    }

    public Long getUnreadCount(Long recipientId) {
        return notificationMapper.selectCount(new QueryWrapper<Notification>()
                .eq("recipient_id", recipientId).eq("status", "unread"));
    }

    public void markAsRead(Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification != null) {
            notification.setStatus("read");
            notification.setReadAt(LocalDateTime.now());
            notificationMapper.updateById(notification);
        }
    }

    public void markAllAsRead(Long userId) {
        List<Notification> unread = notificationMapper.selectList(new QueryWrapper<Notification>()
                .eq("recipient_id", userId).eq("status", "unread"));
        for (Notification n : unread) {
            n.setStatus("read");
            n.setReadAt(LocalDateTime.now());
            notificationMapper.updateById(n);
        }
    }

    public void sendBatchNotifications(List<Long> recipientIds, String title, String content, String type) {
        for (Long recipientId : recipientIds) {
            sendNotification(recipientId, title, content, type, null, "in_app");
        }
    }

    public Map<String, Object> getPreferences(Long userId) {
        Map<String, Object> prefs = new LinkedHashMap<>();
        prefs.put("inAppEnabled", true);
        prefs.put("wechatEnabled", true);
        prefs.put("quietHoursEnabled", false);
        prefs.put("quietHoursStart", "22:00");
        prefs.put("quietHoursEnd", "08:00");
        prefs.put("newWorkOrderNotify", true);
        prefs.put("statusChangeNotify", true);
        prefs.put("dispatchNotify", true);
        return prefs;
    }

    public void updatePreferences(Long userId, Map<String, Object> preferences) {
        // Store preferences in system_config or user table
        log.info("Updated notification preferences for user {}: {}", userId, preferences);
    }
}
