package com.smartfinance.service;

import com.smartfinance.entity.Notification;
import java.util.List;

public interface NotificationService {
    void createNotification(Long userId, String title, String message, String type);
    List<Notification> getUnreadNotifications(Long userId);
    List<Notification> getAllNotifications(Long userId);
    void markAllAsRead(Long userId);
    long getUnreadCount(Long userId);
}
