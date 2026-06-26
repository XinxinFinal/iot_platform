package com.iotplatform.ruleengine.infrastructure.feign;

import com.iotplatform.framework.common.result.Result;
import com.iotplatform.ruleengine.infrastructure.feign.dto.ActiveAiModelDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 调 auth-service 内部接口，获取当前启用的 AI 模型配置。
 *
 * @author IoT Platform
 */
@FeignClient(name = "auth-service", path = "/internal/ai")
public interface AuthAiConfigClient {

    @GetMapping("/active-model")
    Result<ActiveAiModelDTO> getActiveModel();
}
