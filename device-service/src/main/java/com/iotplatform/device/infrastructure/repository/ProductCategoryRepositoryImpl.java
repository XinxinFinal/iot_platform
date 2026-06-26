package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.device.domain.entity.ProductCategory;
import com.iotplatform.device.domain.repository.ProductCategoryRepository;
import com.iotplatform.device.infrastructure.mapper.ProductCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 产品品类仓储实现
 */
@Repository
@RequiredArgsConstructor
public class ProductCategoryRepositoryImpl implements ProductCategoryRepository {

    private final ProductCategoryMapper productCategoryMapper;

    @Override
    public Optional<ProductCategory> findById(String id) {
        ProductCategory category = productCategoryMapper.selectById(id);
        return Optional.ofNullable(category);
    }

    @Override
    public Optional<ProductCategory> findByCategoryCode(String categoryCode) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getCategoryCode, categoryCode);
        ProductCategory category = productCategoryMapper.selectOne(wrapper);
        return Optional.ofNullable(category);
    }

    @Override
    public List<ProductCategory> findByParentId(String parentId) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getParentId, parentId);
        return productCategoryMapper.selectList(wrapper);
    }

    @Override
    public List<ProductCategory> findByLevel(Integer level) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getLevel, level);
        return productCategoryMapper.selectList(wrapper);
    }

    @Override
    public List<ProductCategory> findRootCategories() {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(ProductCategory::getParentId);
        wrapper.or()
                .eq(ProductCategory::getParentId, "");
        return productCategoryMapper.selectList(wrapper);
    }

    @Override
    public ProductCategory save(ProductCategory category) {
        productCategoryMapper.insert(category);
        return category;
    }

    @Override
    public ProductCategory update(ProductCategory category) {
        productCategoryMapper.updateById(category);
        return category;
    }

    @Override
    public void deleteById(String id) {
        productCategoryMapper.deleteById(id);
    }

    @Override
    public long countByParentId(String parentId) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getParentId, parentId);
        return productCategoryMapper.selectCount(wrapper);
    }
}