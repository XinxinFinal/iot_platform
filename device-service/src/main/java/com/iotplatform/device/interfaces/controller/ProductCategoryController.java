package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.ProductCategoryService;
import com.iotplatform.device.interfaces.dto.request.CreateProductCategoryCommand;
import com.iotplatform.device.interfaces.dto.response.ProductCategoryVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品品类控制器
 */
@RestController
@RequestMapping("/api/v1/product-categories")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;

    /**
     * 创建设备品类
     */
    @PostMapping
    public Result<ProductCategoryVO> createCategory(@Valid @RequestBody CreateProductCategoryCommand command) {
        ProductCategoryVO vo = productCategoryService.createCategory(command);
        return Result.success(vo);
    }

    /**
     * 更新设备品类
     */
    @PutMapping("/{id}")
    public Result<ProductCategoryVO> updateCategory(@PathVariable(name = "id") String id,
                                                     @RequestBody CreateProductCategoryCommand command) {
        ProductCategoryVO vo = productCategoryService.updateCategory(id, command);
        return Result.success(vo);
    }

    /**
     * 获取品类详情
     */
    @GetMapping("/{id}")
    public Result<ProductCategoryVO> getCategory(@PathVariable(name = "id") String id) {
        ProductCategoryVO vo = productCategoryService.getCategory(id);
        return Result.success(vo);
    }

    /**
     * 删除设备品类
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable(name = "id") String id) {
        productCategoryService.deleteCategory(id);
        return Result.success();
    }

    /**
     * 查询品类列表（树形）
     */
    @GetMapping
    public Result<List<ProductCategoryVO>> listCategories() {
        List<ProductCategoryVO> categories = productCategoryService.listCategories();
        return Result.success(categories);
    }

    /**
     * 查询子品类
     */
    @GetMapping("/children")
    public Result<List<ProductCategoryVO>> listByParentId(@RequestParam(name = "parentId") String parentId) {
        List<ProductCategoryVO> children = productCategoryService.listByParentId(parentId);
        return Result.success(children);
    }
}