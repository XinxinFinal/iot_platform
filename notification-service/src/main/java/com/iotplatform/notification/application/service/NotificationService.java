package com.iotplatform.notification.application.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.result.PageResult;
import com.iotplatform.notification.domain.entity.Notification;
import com.iotplatform.notification.domain.repository.NotificationRepository;
import com.iotplatform.notification.domain.repository.NotificationQueryCriteria;
import com.iotplatform.notification.interfaces.dto.request.CreateNotificationCommand;
import com.iotplatform.notification.interfaces.dto.request.NotificationQuery;
import com.iotplatform.notification.interfaces.dto.response.NotificationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * 通知服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * 发送通知
     */
    @Transactional
    public NotificationVO sendNotification(CreateNotificationCommand command) {
        log.info("发送通知, type={}, recipient={}", command.getType(), command.getRecipient());

        Notification notification = new Notification();
        BeanUtils.copyProperties(command, notification);
        fillDefaults(notification);
        notification.setStatus("PENDING");
        notification.setReadStatus("UNREAD");
        notification.setRetryCount(0);

        Notification saved = notificationRepository.save(notification);
        log.info("通知已创建, notificationId={}", saved.getId());

        // 实际发送逻辑
        sendNotificationAsync(saved);

        return convertToVO(saved);
    }

    /**
     * 异步发送通知
     */
    private void sendNotificationAsync(Notification notification) {
        try {
            // TODO: 根据通知类型调用不同的发送渠道
            // SMS -> 短信网关
            // EMAIL -> 邮件网关
            // PUSH -> 推送服务
            // WEBSOCKET -> WebSocket服务

            notification.setStatus("SENT");
            notification.setSendTime(LocalDateTime.now());
            notificationRepository.update(notification);
            log.info("通知发送成功, notificationId={}", notification.getId());
        } catch (Exception e) {
            log.error("通知发送失败, notificationId={}, error={}", notification.getId(), e.getMessage());
            notification.setStatus("FAILED");
            notification.setErrorMessage(e.getMessage());
            notification.setRetryCount(notification.getRetryCount() + 1);
            notificationRepository.update(notification);
        }
    }

    /**
     * 获取通知详情
     */
    @Transactional(readOnly = true)
    public NotificationVO getNotification(String id) {
        log.debug("获取通知详情, notificationId={}", id);

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("通知不存在"));
        return convertToVO(notification);
    }

    /**
     * 查询通知列表
     */
    @Transactional(readOnly = true)
    public PageResult<NotificationVO> queryNotifications(NotificationQuery query) {
        log.debug("查询通知列表, tenantId={}", query.getTenantId());

        NotificationQueryCriteria criteria = buildCriteria(query);
        Page<Notification> page = notificationRepository.findByCriteria(criteria);
        return PageResult.of(
                page.getRecords().stream().map(this::convertToVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize()
        );
    }

    /**
     * 删除通知
     */
    @Transactional
    public void deleteNotification(String id) {
        log.info("删除通知, notificationId={}", id);

        notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("通知不存在"));
        notificationRepository.deleteById(id);

        log.info("通知删除成功, notificationId={}", id);
    }

    /**
     * 重试发送失败的通知
     */
    @Transactional
    public void retryFailedNotification(String id) {
        log.info("重试发送通知, notificationId={}", id);

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("通知不存在"));

        if (!"FAILED".equals(notification.getStatus())) {
            throw new BusinessException("只能重试失败的通知");
        }

        notification.setStatus("PENDING");
        notification.setErrorMessage(null);
        notificationRepository.update(notification);

        sendNotificationAsync(notification);
    }

    /**
     * 标记通知为已读
     */
    @Transactional
    public void markAsRead(String id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("通知不存在"));
        if (!"READ".equals(notification.getReadStatus())) {
            notification.setReadStatus("READ");
            notificationRepository.update(notification);
        }
    }

    /**
     * 标记租户下全部通知为已读
     */
    @Transactional
    public void markAllAsRead(Long tenantId) {
        notificationRepository.markAllAsRead(tenantId == null ? 1L : tenantId);
    }

    /**
     * 统计未读通知数
     */
    @Transactional(readOnly = true)
    public long countUnread(Long tenantId) {
        return notificationRepository.countUnread(tenantId == null ? 1L : tenantId);
    }

    private NotificationVO convertToVO(Notification notification) {
        NotificationVO vo = new NotificationVO();
        BeanUtils.copyProperties(notification, vo);
        vo.setMessage(notification.getContent());
        if (notification.getCreatedTime() != null) {
            vo.setCreatedTime(notification.getCreatedTime().toString());
        }
        if (notification.getSendTime() != null) {
            vo.setSendTime(notification.getSendTime().toString());
        }
        return vo;
    }

    private NotificationQueryCriteria buildCriteria(NotificationQuery query) {
        NotificationQueryCriteria criteria = new NotificationQueryCriteria();
        criteria.setTenantId(query.getTenantId() == null ? 1L : query.getTenantId());
        criteria.setDeviceId(query.getDeviceId());
        criteria.setStatus(toUpper(query.getStatus()));
        criteria.setCategory(toUpper(query.getCategory()));
        criteria.setLevel(toUpper(query.getLevel()));
        criteria.setReadStatus(toUpper(query.getReadStatus()));
        criteria.setCurrent(query.getCurrent() == null || query.getCurrent() < 1 ? 1 : query.getCurrent());
        criteria.setSize(query.getSize() == null || query.getSize() < 1 ? 10 : query.getSize());

        String type = toUpper(query.getType());
        if (StringUtils.hasText(type)) {
            if ("ALERT".equals(type) || "ALARM".equals(type)) {
                criteria.setCategory("ALARM");
            } else if ("INFO".equals(type) || "WARNING".equals(type) || "ERROR".equals(type) || "CRITICAL".equals(type)) {
                criteria.setLevel(type);
            } else if ("SYSTEM".equals(type) || "NOTICE".equals(type)) {
                criteria.setCategory(type);
            } else {
                criteria.setType(type);
            }
        }
        return criteria;
    }

    private void fillDefaults(Notification notification) {
        notification.setType(defaultUpper(notification.getType(), "IN_APP"));
        notification.setCategory(defaultUpper(notification.getCategory(), "NOTICE"));
        notification.setLevel(defaultUpper(notification.getLevel(), "INFO"));
        notification.setRecipient(defaultText(notification.getRecipient(), "admin"));
        notification.setTenantId(notification.getTenantId() == null ? 1L : notification.getTenantId());
        if ("ALARM".equals(notification.getCategory())) {
            notification.setAlarmStatus(defaultUpper(notification.getAlarmStatus(), "ACTIVE"));
        }
    }

    private String defaultText(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value.trim() : defaultValue;
    }

    private String defaultUpper(String value, String defaultValue) {
        String normalized = toUpper(value);
        return StringUtils.hasText(normalized) ? normalized : defaultValue;
    }

    private String toUpper(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase(Locale.ROOT) : value;
    }
}
