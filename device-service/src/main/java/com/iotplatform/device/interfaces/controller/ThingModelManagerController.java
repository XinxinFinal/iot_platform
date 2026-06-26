package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.ThingModelService;
import com.iotplatform.device.interfaces.dto.request.UpdateThingModelCommand;
import com.iotplatform.device.interfaces.dto.response.ThingModelVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 物模型管理控制器（独立路径）
 */
@RestController
@RequestMapping("/thing-models")
@RequiredArgsConstructor
public class ThingModelManagerController {

    private final ThingModelService thingModelService;

    /**
     * 获取物模型详情
     */
    @GetMapping("/{id}")
    public Result<ThingModelVO> getThingModel(@PathVariable("id") String id) {
        ThingModelVO vo = thingModelService.getThingModel(id);
        return Result.success(vo);
    }

    /**
     * 更新物模型
     */
    @PutMapping("/{id}")
    public Result<ThingModelVO> updateThingModel(@PathVariable("id") String id,
                                                  @Valid @RequestBody UpdateThingModelCommand command) {
        ThingModelVO vo = thingModelService.updateThingModel(id, command);
        return Result.success(vo);
    }

    /**
     * 删除物模型
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteThingModel(@PathVariable("id") String id) {
        thingModelService.deleteThingModel(id);
        return Result.success();
    }
}