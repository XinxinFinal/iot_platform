package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.Product;

import java.util.List;
import java.util.Optional;

/**
 * 产品仓储接口
 */
public interface ProductRepository {

    /**
     * 根据ID查询
     */
    Optional<Product> findById(String id);

    /**
     * 根据产品编码查询
     */
    Optional<Product> findByProductCode(String productCode);

    /**
     * 根据 ProductKey 查询
     */
    Optional<Product> findByProductKey(String productKey);

    /**
     * 根据品类ID查询产品列表
     */
    List<Product> findByCategoryId(String categoryId);

    /**
     * 根据租户ID查询产品列表
     */
    List<Product> findByTenantId(Long tenantId);

    /**
     * 根据状态查询产品列表
     */
    List<Product> findByStatus(String status);

    /**
     * 根据关键字模糊搜索产品
     */
    List<Product> searchByKeyword(Long tenantId, String keyword);

    /**
     * 保存产品
     */
    Product save(Product product);

    /**
     * 更新产品
     */
    Product update(Product product);

    /**
     * 删除产品
     */
    void deleteById(String id);

    /**
     * 统计品类下产品数量
     */
    long countByCategoryId(String categoryId);

    /**
     * 统计租户下产品数量
     */
    long countByTenantId(Long tenantId);
}