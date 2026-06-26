package com.iotplatform.aidiagnosis.infrastructure.feign.dto;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 远程分页结果 DTO
 *
 * @author IoT Platform
 */
@Data
public class PageResultDTO<T> {

    private List<T> records = Collections.emptyList();
    private long total;
    private long size;
    private long current;
}
