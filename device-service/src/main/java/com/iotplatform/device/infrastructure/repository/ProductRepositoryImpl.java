package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.device.domain.entity.Product;
import com.iotplatform.device.domain.repository.ProductRepository;
import com.iotplatform.device.infrastructure.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 产品仓储实现
 */
@Repository
@RequiredArgsConstructor
public class ProductRepositoryImpl implements ProductRepository {

    private final ProductMapper productMapper;

    @Override
    public Optional<Product> findById(String id) {
        Product product = productMapper.selectById(id);
        return Optional.ofNullable(product);
    }

    @Override
    public Optional<Product> findByProductCode(String productCode) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getProductCode, productCode);
        Product product = productMapper.selectOne(wrapper);
        return Optional.ofNullable(product);
    }

    @Override
    public Optional<Product> findByProductKey(String productKey) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getProductKey, productKey);
        return Optional.ofNullable(productMapper.selectOne(wrapper));
    }

    @Override
    public List<Product> findByCategoryId(String categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getCategoryId, categoryId);
        return productMapper.selectList(wrapper);
    }

    @Override
    public List<Product> findByTenantId(Long tenantId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getTenantId, tenantId);
        return productMapper.selectList(wrapper);
    }

    @Override
    public List<Product> findByStatus(String status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, status);
        return productMapper.selectList(wrapper);
    }

    @Override
    public List<Product> searchByKeyword(Long tenantId, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (tenantId != null) {
            wrapper.eq(Product::getTenantId, tenantId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getProductName, keyword);
        }
        return productMapper.selectList(wrapper);
    }

    @Override
    public Product save(Product product) {
        productMapper.insert(product);
        return product;
    }

    @Override
    public Product update(Product product) {
        productMapper.updateById(product);
        return product;
    }

    @Override
    public void deleteById(String id) {
        productMapper.deleteById(id);
    }

    @Override
    public long countByCategoryId(String categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getCategoryId, categoryId);
        return productMapper.selectCount(wrapper);
    }

    @Override
    public long countByTenantId(Long tenantId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getTenantId, tenantId);
        return productMapper.selectCount(wrapper);
    }
}