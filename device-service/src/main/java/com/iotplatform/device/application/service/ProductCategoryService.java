package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.ProductCategory;
import com.iotplatform.device.domain.repository.ProductCategoryRepository;
import com.iotplatform.device.interfaces.dto.request.CreateProductCategoryCommand;
import com.iotplatform.device.interfaces.dto.response.ProductCategoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 产品品类服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductCategoryService {

    private final ProductCategoryRepository productCategoryRepository;

    /**
     * 创建设备品类
     */
    @Transactional
    public ProductCategoryVO createCategory(CreateProductCategoryCommand command) {
        log.info("创建设备品类, categoryCode={}, categoryName={}",
                command.getCategoryCode(), command.getCategoryName());

        // 检查品类编码是否已存在
        productCategoryRepository.findByCategoryCode(command.getCategoryCode())
                .ifPresent(c -> {
                    throw new RuntimeException("品类编码已存在");
                });

        ProductCategory category = new ProductCategory();
        BeanUtils.copyProperties(command, category);

        // 设置层级
        if (command.getParentId() == null || command.getParentId().isEmpty()) {
            category.setLevel(1);
        } else {
            // 获取父品类层级并加1
            productCategoryRepository.findById(command.getParentId())
                    .ifPresent(parent -> category.setLevel(parent.getLevel() + 1));
        }

        ProductCategory saved = productCategoryRepository.save(category);
        log.info("设备品类创建成功, categoryId={}", saved.getId());
        return convertToVO(saved);
    }

    /**
     * 更新设备品类
     */
    @Transactional
    public ProductCategoryVO updateCategory(String id, CreateProductCategoryCommand command) {
        log.info("更新设备品类, categoryId={}", id);

        ProductCategory category = productCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("品类不存在"));

        if (command.getCategoryName() != null) {
            category.setCategoryName(command.getCategoryName());
        }
        if (command.getDescription() != null) {
            category.setDescription(command.getDescription());
        }
        if (command.getIconUrl() != null) {
            category.setIconUrl(command.getIconUrl());
        }

        ProductCategory updated = productCategoryRepository.update(category);
        log.info("设备品类更新成功, categoryId={}", updated.getId());
        return convertToVO(updated);
    }

    /**
     * 获取品类详情
     */
    @Transactional(readOnly = true)
    public ProductCategoryVO getCategory(String id) {
        log.debug("获取品类详情, categoryId={}", id);

        ProductCategory category = productCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("品类不存在"));
        return convertToVO(category);
    }

    /**
     * 删除设备品类
     */
    @Transactional
    public void deleteCategory(String id) {
        log.info("删除设备品类, categoryId={}", id);

        productCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("品类不存在"));

        // 检查是否有子品类
        if (productCategoryRepository.countByParentId(id) > 0) {
            throw new RuntimeException("该品类下存在子品类，无法删除");
        }

        productCategoryRepository.deleteById(id);
        log.info("设备品类删除成功, categoryId={}", id);
    }

    /**
     * 查询品类列表（树形）
     */
    @Transactional(readOnly = true)
    public List<ProductCategoryVO> listCategories() {
        log.debug("查询所有品类");

        List<ProductCategory> allCategories = productCategoryRepository.findRootCategories();
        return allCategories.stream()
                .map(this::convertToVO)
                .toList();
    }

    /**
     * 查询子品类
     */
    @Transactional(readOnly = true)
    public List<ProductCategoryVO> listByParentId(String parentId) {
        log.debug("查询子品类, parentId={}", parentId);

        List<ProductCategory> children = productCategoryRepository.findByParentId(parentId);
        return children.stream()
                .map(this::convertToVO)
                .toList();
    }

    private ProductCategoryVO convertToVO(ProductCategory category) {
        ProductCategoryVO vo = new ProductCategoryVO();
        BeanUtils.copyProperties(category, vo);
        if (category.getCreatedTime() != null) {
            vo.setCreatedTime(category.getCreatedTime().toString());
        }
        return vo;
    }
}