# IoT Platform 项目进度

> 最后更新：2026-05-10

---

## 第一阶段：基础框架搭建 ✅ 完成

### 1.1 项目骨架

| 模块 | 路径 | 状态 | 说明 |
|------|------|------|------|
| 根 POM | `pom.xml` | ✅ | 聚合所有服务模块 |
| 父 POM | `iot-platform-parent/pom.xml` | ✅ | 统一版本管理（Spring Boot 3.3.0, Cloud 2023.0.4 等） |

### 1.2 iot-platform-framework（公共组件）

| 组件 | 路径 | 状态 |
|------|------|------|
| 统一响应 | `common/result/Result, ResultCode, PageResult` | ✅ |
| 异常处理 | `common/exception/BusinessException, GlobalExceptionHandler` | ✅ |
| 常量 | `common/constant/CommonConstant, RedisKeyConstant` | ✅ |
| 工具类 | `common/util/IdGenerator, JsonUtils` | ✅ |
| 枚举基类 | `common/enums/CodeEnum` | ✅ |
| MyBatis-Plus 配置 | `data/mybatis/MybatisPlusConfig, SysTenantLineHandler` | ✅ |
| Redis 配置 | `data/redis/RedisConfig, RedisTemplateHelper` | ✅ |
| JWT 认证 | `security/jwt/JwtTokenProvider, JwtAuthFilter` | ✅ |
| 日志拦截器 | `web/interceptor/LogInterceptor` | ✅ |
| gRPC 客户端 | `rpc/grpc/GrpcClientConfig` | ✅ |

### 1.3 iot-platform-gateway（API 网关）

| 组件 | 状态 |
|------|------|
| 网关启动类 | ✅ |
| JWT 过滤器 | ✅ |
| 路由配置（初步） | ✅ |

### 1.4 data-collection-service（数据采集服务）

| 组件 | 状态 |
|------|------|
| pom.xml | ✅ |
| application.yml | ✅ |
| DataCollectionApplication | ✅ |
| **Domain 层** | |
| `DeviceData` | ✅ |
| `DeviceDataRepository` | ✅ |
| **Infrastructure 层** | |
| `TimeSeriesAdapter` | ✅ |
| `ClickHouseAdapter` | ✅ |
| `TDengineAdapter`（预留） | ✅ |
| `InfluxDBAdapter`（预留） | ✅ |
| `TimeSeriesDatabaseFactory` | ✅ |
| `DeviceDataRepositoryImpl` | ✅ |
| **Application 层** | |
| `DataCollectionService` | ✅ |
| **Interfaces 层** | |
| `DataCollectionController` | ✅ |
| `DeviceDataRequest` | ✅ |
| `DeviceDataBatchRequest` | ✅ |
| `DeviceDataResponse` | ✅ |

### 1.5 auth-service（认证服务）

#### Domain 层

| 实体 | 状态 |
|------|------|
| `SysUser` | ✅ |
| `SysRole` | ✅ |
| `SysPermission` | ✅ |
| `SysMenu` | ✅ |
| `SysUserRole` | ✅ |
| `SysRolePermission` | ✅ |

| 仓储接口 | 状态 |
|------|------|
| `SysUserRepository` | ✅ |
| `SysRoleRepository` | ✅ |
| `SysMenuRepository` | ✅ |

#### Infrastructure 层

| 组件 | 状态 |
|------|------|
| `SysUserMapper` + `SysUserMapper.xml` | ✅ |
| `SysRoleMapper` + `SysRoleMapper.xml` | ✅ |
| `SysMenuMapper` + `SysMenuMapper.xml` | ✅ |
| `SysUserRepositoryImpl` | ✅ |
| `SysRoleRepositoryImpl` | ✅ |
| `SysMenuRepositoryImpl` | ✅ |

#### Application 层

| 服务 | 状态 |
|------|------|
| `AuthService` | ✅ |
| `UserService` | ✅ |
| `MenuService` | ✅ |

#### Interfaces 层

| 组件 | 状态 |
|------|------|
| `AuthController` | ✅ |
| `UserController` | ✅ |
| `MenuController` | ✅ |
| `LoginRequest` / `LoginVO` | ✅ |
| `CreateUserCommand` / `UpdateUserCommand` / `UserQuery` | ✅ |
| `UserVO` / `MenuTreeVO` | ✅ |

### 1.6 数据库脚本

| 文件 | 说明 | 状态 |
|------|------|------|
| `1_sys_user.sql` | 用户表 | ✅ |
| `2_sys_role.sql` | 角色表 | ✅ |
| `3_sys_permission.sql` | 权限表 | ✅ |
| `4_sys_user_role.sql` | 用户角色关联表 | ✅ |
| `5_sys_role_permission.sql` | 角色权限关联表 | ✅ |
| `6_sys_menu.sql` | 菜单表 | ✅ |
| `7_sys_login_log.sql` | 登录日志表 | ✅ |
| `8_init_data.sql` | 初始数据（admin 用户等） | ✅ |

**字段规范**：`created_time` / `updated_time`（已统一）

---

## 第二阶段：服务联调与配置 ✅ 完成

### 2.1 已完成

| 任务 | 状态 | 备注 |
|------|------|------|
| 重新构建并启动服务（注册 Nacos） | ✅ | auth-service:8081, gateway:8089 |
| 初始化 MySQL 数据库 | ✅ | SQL 脚本已执行 |
| **测试 auth-service 接口** | ⏳ | POST http://localhost:8081/auth/login |

### 2.2 启动顺序

```
1. Nacos（127.0.0.1:8848）
2. MySQL（182.61.144.246:3306）
3. Redis（182.61.144.246:6379）
4. auth-service（8081）
5. gateway（8089）
```

### 2.3 接口测试

| 接口 | 方法 | 地址 | 状态 |
|------|------|------|------|
| 登录 | POST | http://localhost:8081/auth/login | ⏳ |

---

## 第三阶段：功能扩展（进行中）

### device-service（设备管理服务）⏳ 开发中

#### Domain 层

| 实体 | 状态 |
|------|------|
| `Device` | ✅ |
| `DeviceGroup` | ✅ |
| `DeviceShadow` | ✅ |
| `ProductCategory` | 🆕 新增 |
| `Product` | 🆕 新增 |
| `ThingModel` | 🆕 新增 |

| 仓储接口 | 状态 |
|------|------|
| `DeviceRepository` | ✅ |
| `DeviceGroupRepository` | ✅ |
| `DeviceShadowRepository` | ✅ |
| `ProductCategoryRepository` | 🆕 新增 |
| `ProductRepository` | 🆕 新增 |
| `ThingModelRepository` | 🆕 新增 |

#### Infrastructure 层

| 组件 | 状态 |
|------|------|
| `DeviceMapper` + `DeviceMapper.xml` | ✅ |
| `DeviceGroupMapper` + `DeviceGroupMapper.xml` | ✅ |
| `DeviceShadowMapper` + `DeviceShadowMapper.xml` | ✅ |
| `DeviceRepositoryImpl` | ✅ |
| `DeviceGroupRepositoryImpl` | ✅ |
| `DeviceShadowRepositoryImpl` | ✅ |
| `ProductCategoryMapper` + `ProductCategoryMapper.xml` | 🆕 新增 |
| `ProductMapper` + `ProductMapper.xml` | 🆕 新增 |
| `ThingModelMapper` + `ThingModelMapper.xml` | 🆕 新增 |
| `ProductCategoryRepositoryImpl` | 🆕 新增 |
| `ProductRepositoryImpl` | 🆕 新增 |
| `ThingModelRepositoryImpl` | 🆕 新增 |

#### Application 层

| 服务 | 状态 |
|------|------|
| `DeviceService` | ✅ |
| `DeviceGroupService` | ✅ |
| `DeviceShadowService` | ✅ |
| `ProductCategoryService` | 🆕 新增 |
| `ProductService` | 🆕 新增 |
| `ThingModelService` | 🆕 新增 |

#### Interfaces 层

| 组件 | 状态 |
|------|------|
| `DeviceController` | ✅ |
| `DeviceGroupController` | ✅ |
| `DeviceShadowController` | ✅ |
| `ProductCategoryController` | 🆕 新增 |
| `ProductController` | 🆕 新增 |
| `ThingModelController` | 🆕 新增 |

#### 虚拟设备支持

| 字段 | 说明 | 状态 |
|------|------|------|
| `isVirtual` | 是否虚拟设备 | 🆕 新增 |
| `virtualConfig` | 虚拟设备配置（JSON） | 🆕 新增 |
| `/devices/{id}/virtual/start` | 启动虚拟设备模拟 | 🆕 新增 |
| `/devices/{id}/virtual/stop` | 停止虚拟设备模拟 | 🆕 新增 |

#### 设备注册与接入（L5 Credentials）

> 详见：[设备注册与接入方案](../docs/device-registration-design.md)

| 功能 | 说明 | 状态 |
|------|------|------|
| 配网Token生成 | App获取配网Token | 📋 待开发 |
| 换取设备凭证 | 设备用Token换Credentials | 📋 待开发 |
| 凭证刷新 | 设备凭证过期刷新 | 📋 待开发 |
| L5认证 | iot_core新增L5认证支持 | 📋 待开发 |

| 数据表 | 说明 | 状态 |
|------|------|------|
| `mqtt_cluster_config` | MQTT集群配置表 | 📋 待开发 |
| `device_credentials` | 设备凭证表 | 📋 待开发 |
| `device_provision_token` | 配网Token表 | 📋 待开发 |

#### SQL 脚本

| 文件 | 说明 | 状态 |
|------|------|------|
| `1_device.sql` | 设备表 | ✅ |
| `2_device_group.sql` | 设备分组表 | ✅ |
| `3_device_shadow.sql` | 设备影子表 | ✅ |
| `4_product_category.sql` | 产品品类表 | 🆕 新增 |
| `5_product.sql` | 产品表 | 🆕 新增 |
| `6_thing_model.sql` | 物模型表 | 🆕 新增 |

### rule-engine-service（规则引擎服务）✅

| 组件 | 状态 |
|------|------|
| 启动类 | ✅ |
| Domain 层 | ✅ |
| Infrastructure 层 | ✅ |
| Application 层 | ✅ |
| Interfaces 层 | ✅ |
| RuleLogMapper | 🆕 新增 |

### notification-service（消息通知服务）✅

| 组件 | 状态 |
|------|------|
| 启动类 | ✅ |
| Domain 层（Notification） | ✅ |
| Infrastructure 层 | ✅ |
| Application 层 | ✅ |
| Interfaces 层 | ✅ |
| SQL 脚本 | ✅ |

### virtual-device-service（虚拟设备服务）✅

| 组件 | 状态 |
|------|------|
| 启动类 | ✅ |
| **协议适配器** | |
| `DeviceProtocolAdapter` | ✅ |
| `MqttAdapter` | ✅ |
| `CoapAdapter` | ✅ |
| `HttpAdapter` | ✅ |
| `ModbusAdapter` | ✅ |
| **应用服务** | |
| `VirtualDeviceService` | ✅ |
| **接口层** | |
| `VirtualDeviceController` | ✅ |

---

## 第四阶段：API 完善与联调（待开始）

- [ ] auth-service 接口测试
- [ ] device-service 接口测试
- [ ] data-collection-service 接口测试
- [ ] rule-engine-service 接口测试
- [ ] notification-service 接口测试
- [ ] virtual-device-service 接口测试
- [ ] 网关路由完善

---

## 技术规范

- 代码规范：`skills/backend-code-standard.md`
- 架构设计：`/Users/guowenlong/IdeaProjects/goproject/IOT_Platform_Detailed_Design_v1.4.md`