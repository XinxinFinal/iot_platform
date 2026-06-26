package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.ProductionService;
import com.iotplatform.device.interfaces.dto.request.BatchCreateDeviceCommand;
import com.iotplatform.device.interfaces.dto.response.DeviceSecretInfoVO;
import com.iotplatform.device.interfaces.dto.response.DeviceVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 生产管理控制器
 *
 * @author IoT Platform
 * @date 2026-05-21
 */
@RestController
@RequestMapping("/api/v1/production")
@RequiredArgsConstructor
public class ProductionController {

    private final ProductionService productionService;

    /**
     * 批量创建设备
     */
    @PostMapping("/devices/batch")
    public Result<List<DeviceVO>> batchCreateDevices(@Valid @RequestBody BatchCreateDeviceCommand command) {
        List<DeviceVO> devices = productionService.batchCreateDevices(command);
        return Result.success(devices);
    }

    /**
     * 获取设备模板列表
     */
    @GetMapping("/devices/templates")
    public Result<List<DeviceVO>> getDeviceTemplates(@RequestParam("productId") String productId) {
        List<DeviceVO> templates = productionService.getDeviceTemplates(productId);
        return Result.success(templates);
    }

    /**
     * 分页查询已投产设备
     */
    @GetMapping("/devices")
    public Result<List<DeviceVO>> listProducedDevices(
            @RequestParam("productId") String productId,
            @RequestParam(value = "groupId", required = false) String groupId) {
        List<DeviceVO> devices = productionService.listProducedDevices(productId, groupId);
        return Result.success(devices);
    }

    /**
     * 生成设备编码
     */
    @GetMapping("/devices/code/generate")
    public Result<String> generateDeviceCode(@RequestParam("productId") String productId) {
        String deviceCode = productionService.generateDeviceCode(productId);
        return Result.success(deviceCode);
    }

    /**
     * 批量导出设备信息（含authKey）
     */
    @GetMapping("/devices/export")
    public ResponseEntity<String> exportDevices(@RequestParam("productId") String productId) {
        String csvContent = productionService.exportDevicesToCsv(productId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "devices_" + productId + ".csv");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvContent);
    }

    /**
     * 批量生成设备AuthKey（补充历史数据）
     */
    @PostMapping("/devices/batch-authkey")
    public Result<Integer> batchGenerateAuthKey(@RequestBody List<String> deviceIds) {
        int count = productionService.batchGenerateAuthKey(deviceIds);
        return Result.success(count);
    }

    /**
     * 导出烧录包（含密钥材料：sn/rootKey/authKey私钥/公钥），受控下载
     */
    @GetMapping("/products/{productId}/burn-package/export")
    public ResponseEntity<String> exportBurnPackage(@PathVariable("productId") String productId) {
        String csvContent = productionService.exportBurnPackageCsv(productId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "burn_package_" + productId + ".csv");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvContent);
    }

    /**
     * 查询产品下设备密钥列表
     */
    @GetMapping("/products/{productId}/secrets")
    public Result<List<DeviceSecretInfoVO>> listSecrets(@PathVariable("productId") String productId) {
        return Result.success(productionService.listSecrets(productId));
    }

    /**
     * 重置单个设备 DeviceSecret（密钥泄露后轮转），旧密钥立即失效
     */
    @PostMapping("/products/{productId}/secrets/{deviceId}/reset")
    public Result<DeviceSecretInfoVO> resetSecret(@PathVariable("productId") String productId,
                                                  @PathVariable("deviceId") String deviceId) {
        return Result.success(productionService.resetDeviceSecret(deviceId));
    }
}