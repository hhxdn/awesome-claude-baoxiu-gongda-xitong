package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.entity.Notification;
import com.repair.mapper.NotificationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    public void sendNotification(Long recipientId, String title, String content, String type, Long relatedId, String channel) {
        Notification notification = Notification.builder()
             .recipientId(recipientId)
           .title(title)
                .content(content)
                .type(type)
            .relatedId(relatedId)
                .channel(channel)
              .status("unread")
                .createdAt(LocalDateTime.now())
                .build();

        notificationMapper.insert(notification);
    }

    public IPage<Notification> getNotifications(Long recipientId, Integer pageNum, Integer pageSize) {
        Page<Notification> page = new Page<>(pageNum, pageSize);
        return notificationMapper.selectPage(page, new QueryWrapper<Notification>()
             .eq("recipient_id", recipientId)
                .orderByDesc("created_at"));
    }

    public void markAsRead(Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification != null) {
        notification.setStatus("read");
            notification.setReadAt(LocalDateTime.now());
            notificationMapper.updateById(notification);
        }
    }

    public Long getUnreadCount(Long recipientId) {
        return notificationMapper.selectCount(new QueryWrapper<Notification>()
                .eq("recipient_id", recipientId)
                .eq("status", "unread"));
    }

    public void sendBatchNotifications(List<Long> recipientIds, String title, String content, String type) {
        for (Long recipientId : recipientIds) {
            sendNotification(recipientId, title, content, type, null, "in_app");
        }
    }

    public List<Notification> getNotificationHistory(Long recipientId) {
        return notificationMapper.selectList(new QueryWrapper<Notification>()
                .eq("recipient_id", recipientId)
              .orderByDesc("created_at"));
    }
}
