package com.iotplatform.device.application.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.device.domain.entity.ThingModelTemplate;
import com.iotplatform.device.infrastructure.mapper.ThingModelTemplateMapper;
import com.iotplatform.device.interfaces.dto.response.ThingModelTemplateVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 物模型标准功能模板服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThingModelTemplateService {

    private final ThingModelTemplateMapper templateMapper;

    /**
     * 获取所有模板
     */
    public List<ThingModelTemplateVO> listAll() {
        LambdaQueryWrapper<ThingModelTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ThingModelTemplate::getSortOrder);
        List<ThingModelTemplate> templates = templateMapper.selectList(wrapper);

        return templates.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 获取模板（按分类分组）
     */
    public Map<String, List<ThingModelTemplateVO>> listGroupedByCategory() {
        List<ThingModelTemplateVO> all = listAll();
        return all.stream()
                .collect(Collectors.groupingBy(ThingModelTemplateVO::getCategory));
    }

    /**
     * 搜索模板
     */
    public List<ThingModelTemplateVO> search(String keyword) {
        LambdaQueryWrapper<ThingModelTemplate> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ThingModelTemplate::getName, keyword)
                    .or()
                    .like(ThingModelTemplate::getIdentifier, keyword)
                    .or()
                    .like(ThingModelTemplate::getDescription, keyword);
        }
        wrapper.orderByAsc(ThingModelTemplate::getSortOrder);
        List<ThingModelTemplate> templates = templateMapper.selectList(wrapper);

        return templates.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取模板
     */
    public ThingModelTemplateVO getById(String id) {
        ThingModelTemplate template = templateMapper.selectById(id);
        if (template == null) {
            return null;
        }
        return convertToVO(template);
    }

    /**
     * 批量获取模板
     */
    public List<ThingModelTemplateVO> listByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<ThingModelTemplate> templates = templateMapper.selectBatchIds(ids);
        return templates.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private ThingModelTemplateVO convertToVO(ThingModelTemplate template) {
        ThingModelTemplateVO vo = new ThingModelTemplateVO();
        BeanUtils.copyProperties(template, vo);
        return vo;
    }
}
