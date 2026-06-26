package com.iotplatform.framework.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页响应包装类
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页码 */
    private long current;

    /** 每页大小 */
    private long size;

    /** 总记录数 */
    private long total;

    /** 总页数 */
    private long pages;

    /** 数据列表 */
    private List<T> records;

    // ─────────────────────────────────────────────────────────────
    // 构造方法
    // ─────────────────────────────────────────────────────────────

    public PageResult() {
    }

    public PageResult(List<T> records, long total, long current, long size) {
        this.records = records;
        this.total = total;
        this.current = current;
        this.size = size;
        this.pages = (total + size - 1) / size; // 向上取整
    }

    // ─────────────────────────────────────────────────────────────
    // 静态工厂方法
    // ─────────────────────────────────────────────────────────────

    /**
     * 创建分页结果
     */
    public static <T> PageResult<T> of(List<T> records, long total, long current, long size) {
        return new PageResult<>(records, total, current, size);
    }

    /**
     * 创建分页结果（从SimplePageResult转换）
     */
    public static <T> PageResult<T> of(SimplePageResult<T> simplePage) {
        return new PageResult<>(simplePage.getRecords(), simplePage.getTotal(), simplePage.getCurrent(), simplePage.getSize());
    }

    // ─────────────────────────────────────────────────────────────
    // 工具方法
    // ─────────────────────────────────────────────────────────────

    /**
     * 是否有下一页
     */
    public boolean hasNext() {
        return current < pages;
    }

    /**
     * 是否有上一页
     */
    public boolean hasPrevious() {
        return current > 1;
    }

    /**
     * 是否为空
     */
    public boolean isEmpty() {
        return records == null || records.isEmpty();
    }

    /**
     * 简单分页结果（不含MyBatis-Plus依赖）
     */
    @Data
    public static class SimplePageResult<T> {
        private List<T> records;
        private long total;
        private long current;
        private long size;
    }
}