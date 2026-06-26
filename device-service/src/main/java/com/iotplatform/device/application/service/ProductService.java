package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.Product;
import com.iotplatform.device.domain.entity.ProductCategory;
import com.iotplatform.device.domain.repository.ProductCategoryRepository;
import com.iotplatform.device.domain.repository.ProductRepository;
import com.iotplatform.device.interfaces.dto.request.CreateProductCommand;
import com.iotplatform.device.interfaces.dto.request.UpdateProductCommand;
import com.iotplatform.device.interfaces.dto.response.ProductVO;
import com.iotplatform.framework.security.context.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 产品服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;

    /**
     * 创建产品
     */
    @Transactional
    public ProductVO createProduct(CreateProductCommand command) {
        log.info("创建产品, productName={}", command.getProductName());

        // 自动生成产品编码：PROD + 时间戳 + 4位随机数
        String productCode = "PROD" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000));
        command.setProductCode(productCode);

        // 检查产品编码是否已存在（理论上不会发生）
        productRepository.findByProductCode(productCode)
                .ifPresent(p -> {
                    throw new RuntimeException("产品编码已存在");
                });

        Product product = new Product();
        BeanUtils.copyProperties(command, product);
        product.setStatus("ENABLED");

        // 从用户上下文获取租户ID
        Long tenantId = UserContextHolder.getTenantId();
        if (tenantId != null) {
            product.setTenantId(tenantId);
        }

        Product saved = productRepository.save(product);
        log.info("产品创建成功, productId={}, productCode={}, tenantId={}", saved.getId(), productCode, tenantId);
        return convertToVO(saved);
    }

    /**
     * 更新产品
     */
    @Transactional
    public ProductVO updateProduct(String id, UpdateProductCommand command) {
        log.info("更新产品, productId={}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产品不存在"));

        if (command.getProductName() != null) {
            product.setProductName(command.getProductName());
        }
        if (command.getCategoryId() != null) {
            product.setCategoryId(command.getCategoryId());
        }
        if (command.getDescription() != null) {
            product.setDescription(command.getDescription());
        }
        if (command.getStatus() != null) {
            product.setStatus(command.getStatus());
        }

        Product updated = productRepository.update(product);
        log.info("产品更新成功, productId={}", updated.getId());
        return convertToVO(updated);
    }

    /**
     * 获取产品详情
     */
    @Transactional(readOnly = true)
    public ProductVO getProduct(String id) {
        log.debug("获取产品详情, productId={}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产品不存在"));
        return convertToVO(product);
    }

    /**
     * 删除产品
     */
    @Transactional
    public void deleteProduct(String id) {
        log.info("删除产品, productId={}", id);

        productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产品不存在"));
        productRepository.deleteById(id);

        log.info("产品删除成功, productId={}", id);
    }

    /**
     * 查询产品列表
     */
    @Transactional(readOnly = true)
    public List<ProductVO> listProducts(Long tenantId, String categoryId, String keyword) {
        log.debug("查询产品列表, tenantId={}, categoryId={}, keyword={}", tenantId, categoryId, keyword);

        List<Product> products;
        if (keyword != null && !keyword.isEmpty()) {
            // 关键字搜索优先
            products = productRepository.searchByKeyword(tenantId, keyword);
        } else if (categoryId != null && !categoryId.isEmpty()) {
            products = productRepository.findByCategoryId(categoryId);
        } else if (tenantId != null) {
            products = productRepository.findByTenantId(tenantId);
        } else {
            products = productRepository.findByStatus("ENABLED");
        }

        return products.stream()
                .map(this::convertToVO)
                .toList();
    }

    private ProductVO convertToVO(Product product) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(product, vo);
        if (product.getCreatedTime() != null) {
            vo.setCreatedTime(product.getCreatedTime().toString());
        }
        // 填充品类名称
        if (product.getCategoryId() != null && !product.getCategoryId().isEmpty()) {
            productCategoryRepository.findById(product.getCategoryId())
                    .ifPresent(cat -> vo.setCategoryName(cat.getCategoryName()));
        }
        return vo;
    }
}