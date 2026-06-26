package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.ThingModel;
import com.iotplatform.device.domain.repository.ThingModelRepository;
import com.iotplatform.device.interfaces.dto.request.CreateThingModelCommand;
import com.iotplatform.device.interfaces.dto.request.UpdateThingModelCommand;
import com.iotplatform.device.interfaces.dto.response.ThingModelVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 物模型服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThingModelService {

    private final ThingModelRepository thingModelRepository;

    /**
     * 创建物模型（DP点）
     */
    @Transactional
    public ThingModelVO createThingModel(String productId, CreateThingModelCommand command) {
        log.info("创建物模型, productId={}, identifier={}, type={}", productId, command.getIdentifier(), command.getType());

        // 检查产品ID和标识符组合是否已存在
        thingModelRepository.findByProductIdAndIdentifier(productId, command.getIdentifier())
                .ifPresent(t -> {
                    throw new RuntimeException("该标识符已存在");
                });

        ThingModel thingModel = new ThingModel();
        thingModel.setProductId(productId);
        // 设置默认值
        if (!StringUtils.hasText(command.getType())) {
            thingModel.setType("PROPERTY");
        } else {
            thingModel.setType(command.getType());
        }
        if (command.getIsFault() == null) {
            thingModel.setIsFault(false);
        } else {
            thingModel.setIsFault(command.getIsFault());
        }
        BeanUtils.copyProperties(command, thingModel);

        ThingModel saved = thingModelRepository.save(thingModel);
        log.info("物模型创建成功, thingModelId={}", saved.getId());
        return convertToVO(saved);
    }

    /**
     * 批量创建物模型
     */
    @Transactional
    public List<ThingModelVO> batchCreateThingModels(String productId, List<CreateThingModelCommand> commands) {
        log.info("批量创建物模型, productId={}, count={}", productId, commands.size());

        List<ThingModel> thingModels = commands.stream()
                .map(command -> {
                    ThingModel tm = new ThingModel();
                    tm.setProductId(productId);
                    if (!StringUtils.hasText(command.getType())) {
                        tm.setType("PROPERTY");
                    } else {
                        tm.setType(command.getType());
                    }
                    if (command.getIsFault() == null) {
                        tm.setIsFault(false);
                    } else {
                        tm.setIsFault(command.getIsFault());
                    }
                    BeanUtils.copyProperties(command, tm);
                    return tm;
                })
                .toList();

        thingModelRepository.batchSave(thingModels);
        log.info("批量创建物模型成功, count={}", thingModels.size());

        return thingModelRepository.findByProductId(productId).stream()
                .map(this::convertToVO)
                .toList();
    }

    /**
     * 更新物模型
     */
    @Transactional
    public ThingModelVO updateThingModel(String id, UpdateThingModelCommand command) {
        log.info("更新物模型, thingModelId={}", id);

        ThingModel thingModel = thingModelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("物模型不存在"));

        // 更新各字段
        if (command.getIdentifier() != null) {
            thingModel.setIdentifier(command.getIdentifier());
        }
        if (command.getName() != null) {
            thingModel.setName(command.getName());
        }
        if (command.getDataType() != null) {
            thingModel.setDataType(command.getDataType());
        }
        if (command.getType() != null) {
            thingModel.setType(command.getType());
        }
        if (command.getUnit() != null) {
            thingModel.setUnit(command.getUnit());
        }
        if (command.getMin() != null) {
            thingModel.setMin(command.getMin());
        }
        if (command.getMax() != null) {
            thingModel.setMax(command.getMax());
        }
        if (command.getStep() != null) {
            thingModel.setStep(command.getStep());
        }
        if (command.getDefaultValue() != null) {
            thingModel.setDefaultValue(command.getDefaultValue());
        }
        if (command.getDescription() != null) {
            thingModel.setDescription(command.getDescription());
        }
        if (command.getIsFault() != null) {
            thingModel.setIsFault(command.getIsFault());
        }
        if (command.getEnumValues() != null) {
            thingModel.setEnumValues(command.getEnumValues());
        }
        if (command.getDataTransferType() != null) {
            thingModel.setDataTransferType(command.getDataTransferType());
        }
        if (command.getReportStrategy() != null) {
            thingModel.setReportStrategy(command.getReportStrategy());
        }
        if (command.getReportInterval() != null) {
            thingModel.setReportInterval(command.getReportInterval());
        }
        if (command.getRemark() != null) {
            thingModel.setRemark(command.getRemark());
        }

        ThingModel updated = thingModelRepository.update(thingModel);
        log.info("物模型更新成功, thingModelId={}", updated.getId());
        return convertToVO(updated);
    }

    /**
     * 更新物模型（兼容CreateThingModelCommand）
     */
    @Transactional
    public ThingModelVO updateThingModel(String id, CreateThingModelCommand command) {
        UpdateThingModelCommand updateCommand = new UpdateThingModelCommand();
        updateCommand.setIdentifier(command.getIdentifier());
        updateCommand.setName(command.getName());
        updateCommand.setDataType(command.getDataType());
        updateCommand.setType(command.getType());
        updateCommand.setUnit(command.getUnit());
        updateCommand.setMin(command.getMin());
        updateCommand.setMax(command.getMax());
        updateCommand.setStep(command.getStep());
        updateCommand.setDefaultValue(command.getDefaultValue());
        updateCommand.setDescription(command.getDescription());
        updateCommand.setIsFault(command.getIsFault());
        updateCommand.setEnumValues(command.getEnumValues());
        updateCommand.setDataTransferType(command.getDataTransferType());
        updateCommand.setReportStrategy(command.getReportStrategy());
        updateCommand.setReportInterval(command.getReportInterval());
        updateCommand.setRemark(command.getRemark());
        return updateThingModel(id, updateCommand);
    }

    /**
     * 获取物模型详情
     */
    @Transactional(readOnly = true)
    public ThingModelVO getThingModel(String id) {
        log.debug("获取物模型详情, thingModelId={}", id);

        ThingModel thingModel = thingModelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("物模型不存在"));
        return convertToVO(thingModel);
    }

    /**
     * 删除物模型
     */
    @Transactional
    public void deleteThingModel(String id) {
        log.info("删除物模型, thingModelId={}", id);

        thingModelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("物模型不存在"));
        thingModelRepository.deleteById(id);

        log.info("物模型删除成功, thingModelId={}", id);
    }

    /**
     * 查询产品下所有物模型
     */
    @Transactional(readOnly = true)
    public List<ThingModelVO> listByProductId(String productId) {
        log.debug("查询产品下所有物模型, productId={}", productId);

        List<ThingModel> thingModels = thingModelRepository.findByProductId(productId);
        return thingModels.stream()
                .map(this::convertToVO)
                .toList();
    }

    /**
     * 查询产品下指定类型的物模型
     */
    @Transactional(readOnly = true)
    public List<ThingModelVO> listByProductIdAndType(String productId, String type) {
        log.debug("查询产品下指定类型物模型, productId={}, type={}", productId, type);

        List<ThingModel> thingModels = thingModelRepository.findByProductIdAndType(productId, type);
        return thingModels.stream()
                .map(this::convertToVO)
                .toList();
    }

    /**
     * 批量从模板创建物模型
     */
    @Transactional
    public List<ThingModelVO> batchCreateFromTemplates(String productId, List<CreateThingModelCommand> templates) {
        log.info("从模板批量创建物模型, productId={}, count={}", productId, templates.size());

        // 检查标识符是否已存在
        for (CreateThingModelCommand command : templates) {
            thingModelRepository.findByProductIdAndIdentifier(productId, command.getIdentifier())
                    .ifPresent(t -> {
                        throw new RuntimeException("标识符 [" + command.getIdentifier() + "] 已存在");
                    });
        }

        List<ThingModel> thingModels = templates.stream()
                .map(command -> {
                    ThingModel tm = new ThingModel();
                    tm.setProductId(productId);
                    if (!StringUtils.hasText(command.getType())) {
                        tm.setType("PROPERTY");
                    } else {
                        tm.setType(command.getType());
                    }
                    if (command.getIsFault() == null) {
                        tm.setIsFault(false);
                    } else {
                        tm.setIsFault(command.getIsFault());
                    }
                    BeanUtils.copyProperties(command, tm);
                    return tm;
                })
                .toList();

        thingModelRepository.batchSave(thingModels);
        log.info("从模板批量创建物模型成功, count={}", thingModels.size());

        return thingModelRepository.findByProductId(productId).stream()
                .map(this::convertToVO)
                .toList();
    }

    private ThingModelVO convertToVO(ThingModel thingModel) {
        ThingModelVO vo = new ThingModelVO();
        BeanUtils.copyProperties(thingModel, vo);
        if (thingModel.getCreatedTime() != null) {
            vo.setCreatedTime(thingModel.getCreatedTime().toString());
        }
        return vo;
    }
}
