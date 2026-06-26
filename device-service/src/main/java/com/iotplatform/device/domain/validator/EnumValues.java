package com.iotplatform.device.domain.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * 枚举值校验注解
 * 格式要求：[{"label":"开启","value":1},{"label":"关闭","value":0}]
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EnumValuesValidator.class)
@Documented
public @interface EnumValues {

    String message() default "枚举值格式错误";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}