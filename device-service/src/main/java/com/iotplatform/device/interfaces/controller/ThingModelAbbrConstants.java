package com.iotplatform.device.interfaces.controller;

/**
 * 物模型字段缩写常量
 * 用于设备端内存优化，减少数据传输量
 *
 * <p>使用场景：设备端固件/SDK 导入时使用缩写版本
 * <p>注意：REST API 导出默认使用完整字段名，仅在 abbr=true 时使用缩写
 *
 * <pre>
 * 缩写映射表：
 * ┌─────────────────┬───────┬──────────────────────────────┐
 * │ 原始字段        │ 缩写  │ 说明                         │
 * ├─────────────────┼───────┼──────────────────────────────┤
 * │ productId       │ pid   │ 产品ID                       │
 * │ version         │ ver   │ 版本号                       │
 * │ exportTime      │ et    │ 导出时间                     │
 * │ property        │ prop  │ 属性定义                     │
 * │ event           │ evnt  │ 事件定义                     │
 * │ service         │ svc   │ 服务定义                     │
 * │ count           │ cnt   │ 数量统计                     │
 * │ fields          │ flds  │ 字段列表                     │
 * │ identifier      │ id    │ 标识符                       │
 * │ name            │ nm    │ 名称                         │
 * │ dataType        │ dt    │ 数据类型                     │
 * │ unit            │ un    │ 单位                         │
 * │ minimum         │ min   │ 最小值                       │
 * │ maximum         │ max   │ 最大值                       │
 * │ step            │ st    │ 步长                         │
 * │ defaultValue    │ dv    │ 默认值                       │
 * │ description     │ ds    │ 描述                         │
 * │ enumValues      │ ev    │ 枚举值                       │
 * │ dataTransferType│ dtt   │ 数据传输类型                 │
 * │ reportStrategy  │ rs    │ 上报策略                     │
 * │ reportInterval  │ ri    │ 上报间隔                     │
 * │ remark          │ rm    │ 备注                         │
 * │ isFault         │ fault │ 是否故障事件                 │
 * └─────────────────┴───────┴──────────────────────────────┘
 * </pre>
 */
public final class ThingModelAbbrConstants {

    private ThingModelAbbrConstants() {
    }

    // ==================== 顶层字段缩写 ====================
    /** 产品ID */
    public static final String PRODUCT_ID = "pid";
    /** 版本号 */
    public static final String VERSION = "ver";
    /** 导出时间 */
    public static final String EXPORT_TIME = "et";

    // ==================== 类型字段缩写 ====================
    /** 属性定义 */
    public static final String PROPERTY = "prop";
    /** 事件定义 */
    public static final String EVENT = "evnt";
    /** 服务定义 */
    public static final String SERVICE = "svc";
    /** 数量统计 */
    public static final String COUNT = "cnt";
    /** 字段列表 */
    public static final String FIELDS = "flds";

    // ==================== 物模型条目字段缩写 ====================
    /** 标识符 */
    public static final String IDENTIFIER = "id";
    /** 名称 */
    public static final String NAME = "nm";
    /** 数据类型 */
    public static final String DATA_TYPE = "dt";
    /** 单位 */
    public static final String UNIT = "un";
    /** 最小值 */
    public static final String MINIMUM = "min";
    /** 最大值 */
    public static final String MAXIMUM = "max";
    /** 步长 */
    public static final String STEP = "st";
    /** 默认值 */
    public static final String DEFAULT_VALUE = "dv";
    /** 描述 */
    public static final String DESCRIPTION = "ds";
    /** 枚举值 */
    public static final String ENUM_VALUES = "ev";
    /** 数据传输类型 */
    public static final String DATA_TRANSFER_TYPE = "dtt";
    /** 上报策略 */
    public static final String REPORT_STRATEGY = "rs";
    /** 上报间隔 */
    public static final String REPORT_INTERVAL = "ri";
    /** 备注 */
    public static final String REMARK = "rm";
    /** 是否故障事件 */
    public static final String IS_FAULT = "fault";
}