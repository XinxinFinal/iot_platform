package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.ThingModelService;
import com.iotplatform.device.interfaces.dto.request.CreateThingModelCommand;
import com.iotplatform.device.interfaces.dto.request.UpdateThingModelCommand;
import com.iotplatform.device.interfaces.dto.response.ThingModelVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 物模型控制器
 */
@RestController
@RequestMapping("api/v1/products/{productId}/thing-models")
@RequiredArgsConstructor
public class ThingModelController {

    private final ThingModelService thingModelService;

    /**
     * 获取产品下所有物模型（支持按类型筛选）
     */
    @GetMapping
    public Result<List<ThingModelVO>> listByProductId(@PathVariable(value = "productId") String productId,
                                                        @RequestParam(name = "type", required = false) String type) {
        List<ThingModelVO> thingModels;
        if (type != null && !type.isEmpty()) {
            thingModels = thingModelService.listByProductIdAndType(productId, type);
        } else {
            thingModels = thingModelService.listByProductId(productId);
        }
        return Result.success(thingModels);
    }

    /**
     * 获取物模型详情
     */
    @GetMapping("/{id}")
    public Result<ThingModelVO> getThingModel(@PathVariable(value = "productId") String productId,
                                               @PathVariable(value = "id") String id) {
        ThingModelVO vo = thingModelService.getThingModel(id);
        return Result.success(vo);
    }

    /**
     * 创建物模型
     */
    @PostMapping
    public Result<ThingModelVO> createThingModel(@PathVariable("productId") String productId,
                                                  @Valid @RequestBody CreateThingModelCommand command) {
        ThingModelVO vo = thingModelService.createThingModel(productId, command);
        return Result.success(vo);
    }

    /**
     * 批量创建物模型
     */
    @PostMapping("/batch")
    public Result<List<ThingModelVO>> batchCreateThingModels(@PathVariable("productId") String productId,
                                                              @Valid @RequestBody List<CreateThingModelCommand> commands) {
        List<ThingModelVO> vos = thingModelService.batchCreateThingModels(productId, commands);
        return Result.success(vos);
    }

    /**
     * 更新物模型
     */
    @PutMapping("/{id}")
    public Result<ThingModelVO> updateThingModel(@PathVariable("productId") String productId,
                                                  @PathVariable("id") String id,
                                                  @Valid @RequestBody UpdateThingModelCommand command) {
        ThingModelVO vo = thingModelService.updateThingModel(id, command);
        return Result.success(vo);
    }

    /**
     * 删除物模型
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteThingModel(@PathVariable("productId") String productId,
                                           @PathVariable("id") String id) {
        thingModelService.deleteThingModel(id);
        return Result.success(null);
    }

    /**
     * 从模板批量创建物模型
     */
    @PostMapping("/from-templates")
    public Result<List<ThingModelVO>> batchCreateFromTemplates(@PathVariable("productId") String productId,
                                                               @Valid @RequestBody List<CreateThingModelCommand> commands) {
        List<ThingModelVO> vos = thingModelService.batchCreateFromTemplates(productId, commands);
        return Result.success(vos);
    }
}
