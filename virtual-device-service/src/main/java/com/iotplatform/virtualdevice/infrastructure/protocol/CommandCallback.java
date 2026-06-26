package com.iotplatform.virtualdevice.infrastructure.protocol;

/**
 * 命令回调
 */
public interface CommandCallback {
    void onSuccess(String result);
    void onFailure(String error);
}