package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.ThingModelTemplateService;
import com.iotplatform.device.interfaces.dto.response.ThingModelTemplateVO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 物模型标准功能模板控制器
 */
@RestController
@RequestMapping("/thing-models/templates")
@RequiredArgsConstructor
public class ThingModelTemplateController {

    private final ThingModelTemplateService templateService;

    /**
     * 获取所有模板（按分类分组）
     */
    @GetMapping
    public Result<Map<String, List<ThingModelTemplateVO>>> listGrouped() {
        Map<String, List<ThingModelTemplateVO>> grouped = templateService.listGroupedByCategory();
        return Result.success(grouped);
    }

    /**
     * 搜索模板
     */
    @GetMapping("/search")
    public Result<List<ThingModelTemplateVO>> search(@RequestParam(required = false) String keyword) {
        List<ThingModelTemplateVO> templates = templateService.search(keyword);
        return Result.success(templates);
    }

    /**
     * 获取模板详情
     */
    @GetMapping("/{id}")
    public Result<ThingModelTemplateVO> getById(@PathVariable("id") String id) {
        ThingModelTemplateVO vo = templateService.getById(id);
        return Result.success(vo);
    }
}
