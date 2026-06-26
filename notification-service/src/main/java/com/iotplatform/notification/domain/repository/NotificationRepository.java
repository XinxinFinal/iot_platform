package com.iotplatform.notification.domain.repository;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iotplatform.notification.domain.entity.Notification;

import java.util.List;
import java.util.Optional;

/**
 * 通知仓储接口
 */
public interface NotificationRepository {

    /**
     * 根据ID查询
     */
    Optional<Notification> findById(String id);

    /**
     * 根据租户ID查询通知列表
     */
    List<Notification> findByTenantId(Long tenantId);

    /**
     * 根据设备ID查询通知列表
     */
    List<Notification> findByDeviceId(String deviceId);

    /**
     * 根据状态查询通知列表
     */
    List<Notification> findByStatus(String status);

    /**
     * 按条件分页查询通知
     */
    Page<Notification> findByCriteria(NotificationQueryCriteria criteria);

    /**
     * 保存通知
     */
    Notification save(Notification notification);

    /**
     * 更新通知
     */
    Notification update(Notification notification);

    /**
     * 删除通知
     */
    void deleteById(String id);

    /**
     * 统计租户下通知数量
     */
    long countByTenantId(Long tenantId);

    /**
     * 统计待发送通知数量
     */
    long countByStatus(String status);

    /**
     * 统计未读通知数量
     */
    long countUnread(Long tenantId);

    /**
     * 标记租户下所有未读通知为已读
     */
    void markAllAsRead(Long tenantId);
}
