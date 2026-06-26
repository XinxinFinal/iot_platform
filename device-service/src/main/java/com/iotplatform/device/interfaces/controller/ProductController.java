package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.ProductService;
import com.iotplatform.device.interfaces.dto.request.CreateProductCommand;
import com.iotplatform.device.interfaces.dto.request.ProductQuery;
import com.iotplatform.device.interfaces.dto.request.UpdateProductCommand;
import com.iotplatform.device.interfaces.dto.response.ProductVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品控制器
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 创建产品
     */
    @PostMapping
    public Result<ProductVO> createProduct(@Valid @RequestBody CreateProductCommand command) {
        ProductVO vo = productService.createProduct(command);
        return Result.success(vo);
    }

    /**
     * 更新产品
     */
    @PutMapping("/{id}")
    public Result<ProductVO> updateProduct(@PathVariable("id") String id,
                                           @RequestBody UpdateProductCommand command) {
        ProductVO vo = productService.updateProduct(id, command);
        return Result.success(vo);
    }

    /**
     * 获取产品详情
     */
    @GetMapping("/{id}")
    public Result<ProductVO> getProduct(@PathVariable("id") String id) {
        ProductVO vo = productService.getProduct(id);
        return Result.success(vo);
    }

    /**
     * 删除产品
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable("id") String id) {
        productService.deleteProduct(id);
        return Result.success();
    }

    /**
     * 查询产品列表
     */
    @GetMapping
    public Result<List<ProductVO>> listProducts(ProductQuery query) {
        List<ProductVO> products = productService.listProducts(query.getTenantId(), query.getCategoryId(), query.getKeyword());
        return Result.success(products);
    }
}