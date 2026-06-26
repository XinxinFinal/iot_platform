package com.iotplatform.auth.interfaces.controller;

import com.iotplatform.auth.application.service.AiModelConfigService;
import com.iotplatform.auth.interfaces.dto.request.AiModelCreateCommand;
import com.iotplatform.auth.interfaces.dto.request.AiModelUpdateCommand;
import com.iotplatform.auth.interfaces.dto.response.AiModelVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 模型配置控制器（系统管理）
 *
 * @author IoT Platform
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ai/models")
@RequiredArgsConstructor
public class AiModelConfigController {

    private final AiModelConfigService service;

    /** 配置列表 */
    @GetMapping
    public Result<List<AiModelVO>> list() {
        return Result.success(service.list());
    }

    /** 配置详情 */
    @GetMapping("/{id}")
    public Result<AiModelVO> get(@PathVariable("id") Long id) {
        return Result.success(service.get(id));
    }

    /** 新建配置 */
    @PostMapping
    public Result<AiModelVO> create(@Valid @RequestBody AiModelCreateCommand command) {
        return Result.success(service.create(command));
    }

    /** 修改配置 */
    @PutMapping("/{id}")
    public Result<AiModelVO> update(@PathVariable("id") Long id,
                                    @RequestBody AiModelUpdateCommand command) {
        return Result.success(service.update(id, command));
    }

    /** 删除配置 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return Result.success();
    }

    /** 启用配置（全局互斥） */
    @PatchMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable("id") Long id) {
        service.enable(id);
        return Result.success();
    }

    /** 连通性测试 */
    @PostMapping("/{id}/test")
    public Result<String> test(@PathVariable("id") Long id) {
        return Result.success(service.test(id));
    }
}
