package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.ProductCategory;

import java.util.List;
import java.util.Optional;

/**
 * 产品品类仓储接口
 */
public interface ProductCategoryRepository {

    /**
     * 根据ID查询
     */
    Optional<ProductCategory> findById(String id);

    /**
     * 根据品类编码查询
     */
    Optional<ProductCategory> findByCategoryCode(String categoryCode);

    /**
     * 根据父品类ID查询子品类
     */
    List<ProductCategory> findByParentId(String parentId);

    /**
     * 根据层级查询品类
     */
    List<ProductCategory> findByLevel(Integer level);

    /**
     * 查询所有根品类
     */
    List<ProductCategory> findRootCategories();

    /**
     * 保存品类
     */
    ProductCategory save(ProductCategory category);

    /**
     * 更新品类
     */
    ProductCategory update(ProductCategory category);

    /**
     * 删除品类
     */
    void deleteById(String id);

    /**
     * 统计父品类下子品类数量
     */
    long countByParentId(String parentId);
}