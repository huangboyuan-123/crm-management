package com.ruiyi.service;

import com.ruiyi.common.Result;

import javax.servlet.http.HttpSession;

public interface NotificationService {
    Result findMyNotifications(Integer pageNum, Integer pageSize, HttpSession session);
    Result getUnreadCount(HttpSession session);
    Result markAsRead(Long id);
    Result markAllAsRead(HttpSession session);
}
