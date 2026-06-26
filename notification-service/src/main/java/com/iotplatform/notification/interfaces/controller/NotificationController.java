package com.iotplatform.notification.interfaces.controller;

import com.iotplatform.notification.application.service.NotificationService;
import com.iotplatform.notification.interfaces.dto.request.CreateNotificationCommand;
import com.iotplatform.notification.interfaces.dto.request.NotificationQuery;
import com.iotplatform.notification.interfaces.dto.response.NotificationVO;
import com.iotplatform.framework.common.result.PageResult;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 通知控制器
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 发送通知
     */
    @PostMapping
    public Result<NotificationVO> sendNotification(@Valid @RequestBody CreateNotificationCommand command) {
        NotificationVO vo = notificationService.sendNotification(command);
        return Result.success(vo);
    }

    /**
     * 获取通知详情
     */
    @GetMapping("/{id}")
    public Result<NotificationVO> getNotification(@PathVariable("id") String id) {
        NotificationVO vo = notificationService.getNotification(id);
        return Result.success(vo);
    }

    /**
     * 查询通知列表
     */
    @GetMapping
    public Result<PageResult<NotificationVO>> queryNotifications(NotificationQuery query) {
        PageResult<NotificationVO> pageResult = notificationService.queryNotifications(query);
        return Result.success(pageResult);
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteNotification(@PathVariable("id") String id) {
        notificationService.deleteNotification(id);
        return Result.success();
    }

    /**
     * 重试发送失败的通知
     */
    @PostMapping("/{id}/retry")
    public Result<Void> retryNotification(@PathVariable("id") String id) {
        notificationService.retryFailedNotification(id);
        return Result.success();
    }

    /**
     * 标记通知为已读
     */
    @PostMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable("id") String id) {
        notificationService.markAsRead(id);
        return Result.success();
    }

    /**
     * 标记全部通知为已读
     */
    @PostMapping("/read-all")
    public Result<Void> markAllAsRead(@RequestParam(value = "tenantId", required = false) Long tenantId) {
        notificationService.markAllAsRead(tenantId);
        return Result.success();
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count")
    public Result<Long> unreadCount(@RequestParam(value = "tenantId", required = false) Long tenantId) {
        return Result.success(notificationService.countUnread(tenantId));
    }
}
