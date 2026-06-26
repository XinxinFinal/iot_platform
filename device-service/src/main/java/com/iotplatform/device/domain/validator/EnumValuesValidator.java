package com.iotplatform.device.domain.validator;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;


/**
 * 枚举值校验器实现
 */
public class EnumValuesValidator implements ConstraintValidator<EnumValues, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 允许为空，由 @NotBlank 等注解控制
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        try {
            JSONArray array = JSON.parseArray(value);

            // 必须是数组
            if (array.isEmpty()) {
                return false;
            }

            for (int i = 0; i < array.size(); i++) {
                JSONObject item = array.getJSONObject(i);

                // 校验 label 字段
                if (!item.containsKey("label") || item.get("label") == null) {
                    return false;
                }
                String label = item.getString("label");
                if (label == null || label.trim().isEmpty()) {
                    return false;
                }

                // 校验 value 字段
                if (!item.containsKey("value") || item.get("value") == null) {
                    return false;
                }
                Object valueObj = item.get("value");
                if (!(valueObj instanceof Number || valueObj instanceof String)) {
                    return false;
                }
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }
}