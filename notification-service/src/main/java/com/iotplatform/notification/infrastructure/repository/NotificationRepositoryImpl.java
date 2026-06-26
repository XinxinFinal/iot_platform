package com.iotplatform.notification.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iotplatform.notification.domain.entity.Notification;
import com.iotplatform.notification.domain.repository.NotificationRepository;
import com.iotplatform.notification.domain.repository.NotificationQueryCriteria;
import com.iotplatform.notification.infrastructure.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 通知仓储实现
 */
@Repository
@RequiredArgsConstructor
public class NotificationRepositoryImpl implements NotificationRepository {

    private final NotificationMapper notificationMapper;

    @Override
    public Optional<Notification> findById(String id) {
        Notification notification = notificationMapper.selectById(id);
        return Optional.ofNullable(notification);
    }

    @Override
    public List<Notification> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getTenantId, tenantId);
        wrapper.orderByDesc(Notification::getCreatedTime);
        return notificationMapper.selectList(wrapper);
    }

    @Override
    public List<Notification> findByDeviceId(String deviceId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getDeviceId, deviceId);
        wrapper.orderByDesc(Notification::getCreatedTime);
        return notificationMapper.selectList(wrapper);
    }

    @Override
    public List<Notification> findByStatus(String status) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getStatus, status);
        return notificationMapper.selectList(wrapper);
    }

    @Override
    public Page<Notification> findByCriteria(NotificationQueryCriteria criteria) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        if (criteria.getTenantId() != null) {
            wrapper.eq(Notification::getTenantId, criteria.getTenantId());
        }
        if (StringUtils.isNotBlank(criteria.getDeviceId())) {
            wrapper.eq(Notification::getDeviceId, criteria.getDeviceId());
        }
        if (StringUtils.isNotBlank(criteria.getStatus())) {
            wrapper.eq(Notification::getStatus, criteria.getStatus());
        }
        if (StringUtils.isNotBlank(criteria.getType())) {
            wrapper.eq(Notification::getType, criteria.getType());
        }
        if (StringUtils.isNotBlank(criteria.getCategory())) {
            wrapper.eq(Notification::getCategory, criteria.getCategory());
        }
        if (StringUtils.isNotBlank(criteria.getLevel())) {
            wrapper.eq(Notification::getLevel, criteria.getLevel());
        }
        if (StringUtils.isNotBlank(criteria.getReadStatus())) {
            wrapper.eq(Notification::getReadStatus, criteria.getReadStatus());
        }
        wrapper.orderByDesc(Notification::getCreatedTime);
        return notificationMapper.selectPage(new Page<>(criteria.getCurrent(), criteria.getSize()), wrapper);
    }

    @Override
    public Notification save(Notification notification) {
        notificationMapper.insert(notification);
        return notification;
    }

    @Override
    public Notification update(Notification notification) {
        notificationMapper.updateById(notification);
        return notification;
    }

    @Override
    public void deleteById(String id) {
        notificationMapper.deleteById(id);
    }

    @Override
    public long countByTenantId(Long tenantId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getTenantId, tenantId);
        return notificationMapper.selectCount(wrapper);
    }

    @Override
    public long countByStatus(String status) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getStatus, status);
        return notificationMapper.selectCount(wrapper);
    }

    @Override
    public long countUnread(Long tenantId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        if (tenantId != null) {
            wrapper.eq(Notification::getTenantId, tenantId);
        }
        wrapper.eq(Notification::getReadStatus, "UNREAD");
        return notificationMapper.selectCount(wrapper);
    }

    @Override
    public void markAllAsRead(Long tenantId) {
        LambdaUpdateWrapper<Notification> wrapper = new LambdaUpdateWrapper<>();
        if (tenantId != null) {
            wrapper.eq(Notification::getTenantId, tenantId);
        }
        wrapper.eq(Notification::getReadStatus, "UNREAD")
                .set(Notification::getReadStatus, "READ");
        notificationMapper.update(null, wrapper);
    }
}
