package com.ruiyi.controller;

import com.ruiyi.common.Result;
import com.ruiyi.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @RequestMapping("/getMyNotifications.do")
    public Result getMyNotifications(Integer pageNum, Integer pageSize, HttpSession session) {
        return notificationService.findMyNotifications(
                pageNum == null ? 1 : pageNum,
                pageSize == null ? 10 : pageSize,
                session);
    }

    @RequestMapping("/getUnreadCount.do")
    public Result getUnreadCount(HttpSession session) {
        return notificationService.getUnreadCount(session);
    }

    @PostMapping("/markAsRead.do")
    public Result markAsRead(Long id) {
        return notificationService.markAsRead(id);
    }

    @PostMapping("/markAllAsRead.do")
    public Result markAllAsRead(HttpSession session) {
        return notificationService.markAllAsRead(session);
    }
}
