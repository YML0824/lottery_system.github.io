# 抽奖系统项目说明文档

## 一、项目概述

### 1.1 项目简介
本项目是一个基于 Spring Boot 3.x 的企业级抽奖系统，支持活动管理、奖品管理、用户管理、抽奖功能和中奖记录查询等核心功能。

### 1.2 技术栈
| 技术 | 版本 | 说明 |
|------|--------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 3.5.8 | 应用框架 |
| MyBatis | 3.0.5 | 持久层框架 |
| MySQL | 8.x | 关系型数据库 |
| Redis | - | 缓存中间件 |
| RabbitMQ | - | 消息队列 |
| Lombok | - | 代码简化工具 |
| Hutool | 5.8.25 | Java 工具库 |
| JWT | 0.11.5 | 令牌认证 |

### 1.3 核心依赖
```xml
<!-- Spring Boot 核心 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- 数据库相关 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>org.mybatis.spring.boot</groupId>
    <artifactId>mybatis-spring-boot-starter</artifactId>
    <version>3.0.5</version>
</dependency>
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
</dependency>

<!-- 消息队列 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>

<!-- 工具库 -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
</dependency>
<dependency>
    <groupId>cn.hutool</groupId>
    <artifactId>hutool-all</artifactId>
    <version>5.8.25</version>
</dependency>

<!-- 第三方服务 -->
<dependency>
    <groupId>com.aliyun</groupId>
    <artifactId>dysmsapi20170525</artifactId>
    <version>4.3.1</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

## 二、项目结构

### 2.1 整体架构
```
lottery-system/
├── src/main/java/com/yml/lotterysystem/
│   ├── common/                    # 公共模块
│   │   ├── config/            # 配置类
│   │   ├── converter/         # 类型转换器
│   │   ├── errorcode/         # 错误码定义
│   │   ├── exception/         # 异常定义
│   │   ├── filter/            # 过滤器
│   │   ├── interceptor/        # 拦截器
│   │   ├── pojo/             # 公共对象
│   │   └── utils/            # 工具类
│   ├── controller/              # 控制器层
│   │   ├── handler/           # 全局异常处理
│   │   ├── param/             # 请求参数
│   │   ├── result/            # 响应结果
│   │   └── *Controller.java  # 控制器
│   ├── dao/                    # 数据访问层
│   │   ├── dataobject/        # 数据库对象
│   │   ├── handler/           # MyBatis 类型处理器
│   │   └── mapper/           # MyBatis Mapper
│   ├── service/                # 业务逻辑层
│   │   ├── activitystatus/    # 活动状态管理
│   │   ├── dto/              # 数据传输对象
│   │   ├── enums/            # 枚举定义
│   │   ├── impl/             # 服务实现
│   │   ├── mq/               # 消息队列处理
│   │   └── *Service.java    # 服务接口
│   └── LotterySystemApplication.java  # 启动类
├── src/main/resources/
│   ├── static/                 # 静态资源
│   │   ├── css/              # 样式文件
│   │   ├── js/               # JavaScript 文件
│   │   ├── pic/              # 图片资源
│   │   └── *.html            # 前端页面
│   ├── application.properties     # 主配置文件
│   ├── application-dev.properties # 开发环境配置
│   └── logback-spring.xml      # 日志配置
└── pom.xml                    # Maven 配置文件
```

### 2.2 分层架构
```
┌─────────────────────────────────────────────────────────┐
│                  Controller 层                     │
│           (接收 HTTP 请求，返回响应)               │
└──────────────────────┬──────────────────────────────┘
                     │
                     ↓
┌─────────────────────────────────────────────────────────┐
│                  Service 层                       │
│           (业务逻辑处理，状态管理)                   │
└──────────────────────┬──────────────────────────────┘
                     │
                     ↓
┌─────────────────────────────────────────────────────────┐
│                  DAO 层                          │
│           (数据库访问，MyBatis 映射)               │
└──────────────────────┬──────────────────────────────┘
                     │
                     ↓
              ┌──────────────┴──────────────┐
              │    MySQL    │    Redis    │
              │    数据库    │    缓存     │
              └──────────────┬──────────────┘
                             │
                             ↓
                     ┌──────────────┴──────────────┐
                     │   RabbitMQ   │   阿里云  │
                     │   消息队列   │   短信/邮件 │
                     └────────────────────────────┘
```

## 三、核心功能模块

### 3.1 用户管理模块
**文件位置**: `controller/UserController.java`, `service/UserService.java`

**主要功能**:
- 用户注册（邮箱注册）
- 用户登录（密码登录、短信登录）
- 用户信息查询
- JWT 令牌生成和验证

**相关接口**:
- `POST /user/register` - 用户注册
- `POST /user/login` - 用户登录
- `POST /user/short-message-login` - 短信登录
- `GET /user/base-user/find-list` - 查询用户列表

### 3.2 活动管理模块
**文件位置**: `controller/ActivityController.java`, `service/ActivityService.java`

**主要功能**:
- 创建抽奖活动
- 查询活动列表
- 查询活动详情
- 活动状态管理（RUNNING/COMPLETED）

**相关接口**:
- `POST /activity/create` - 创建活动
- `GET /activity/find-list` - 查询活动列表
- `POST /activity/detail/find` - 查询活动详情

**状态管理**:
- 使用责任链模式管理活动状态
- 支持活动、奖品、用户状态的联动更新

### 3.3 奖品管理模块
**文件位置**: `controller/PrizeController.java`, `service/PrizeService.java`

**主要功能**:
- 创建奖品
- 查询奖品列表
- 奖品图片上传

**相关接口**:
- `POST /prize/create` - 创建奖品
- `GET /prize/find-list` - 查询奖品列表

### 3.4 抽奖模块
**文件位置**: `controller/DrawPrizeController.java`, `service/DrawPrizeService.java`

**主要功能**:
- 执行抽奖操作
- MQ 异步处理抽奖结果
- 保存中奖记录
- 发送中奖通知（邮件、短信）

**相关接口**:
- `POST /draw-prize` - 执行抽奖
- `POST /winning-records/show` - 查询中奖记录
- `POST /clear-cache` - 清除缓存

**抽奖流程**:
```
1. 前端发送抽奖请求
   ↓
2. Controller 接收请求，发送到 MQ
   ↓
3. MQ 消费者处理消息
   ↓
4. 校验活动、奖品、用户状态
   ↓
5. 状态扭转（活动、奖品、用户）
   ↓
6. 保存中奖记录到数据库
   ↓
7. 缓存中奖记录到 Redis
   ↓
8. 异步发送中奖通知（邮件、短信）
```

### 3.5 中奖记录模块
**文件位置**: `dao/mapper/WinningRecordMapper.java`

**主要功能**:
- 批量插入中奖记录
- 查询中奖记录（按活动、按奖品）
- 删除中奖记录
- 统计中奖记录数量

**缓存策略**:
- 奖品维度缓存：`WINNING_RECORDS_{activityId}_{prizeId}`
- 活动维度缓存：`WINNING_RECORDS_{activityId}`
- 缓存过期时间：2 天

## 四、核心配置

### 4.1 数据库配置
**文件**: `application-dev.properties`

```properties
# MySQL 数据库配置
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/lottery_system?characterEncoding=utf8&useSSL=false
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:your_password}

# MyBatis 配置
mybatis.configuration.map-underscore-to-camel-case=true
mybatis.type-handlers-package=com.yml.lotterysystem.dao.handler
```

### 4.2 Redis 配置
```properties
# Redis 配置 Spring boot 3.x
spring.data.redis.host=${REDIS_HOST:localhost}
spring.data.redis.port=${REDIS_PORT:6379}
spring.data.redis.timeout=60s
spring.data.redis.lettuce.pool.max-active=8
spring.data.redis.lettuce.pool.max-idle=8
spring.data.redis.lettuce.pool.min-idle=0
spring.data.redis.lettuce.pool.max-wait=5s
```

### 4.3 RabbitMQ 配置
```properties
# MQ 配置
spring.rabbitmq.host=${RABBITMQ_HOST:localhost}
spring.rabbitmq.port=${RABBITMQ_PORT:5672}
spring.rabbitmq.username=${RABBITMQ_USERNAME:admin}
spring.rabbitmq.password=${RABBITMQ_PASSWORD:your_password}
spring.rabbitmq.listener.simple.acknowledge-mode=auto
spring.rabbitmq.listener.simple.retry.enabled=true
spring.rabbitmq.listener.simple.retry.max-attempts=5
```

### 4.4 文件上传配置
```properties
# 文件上传
pic.local-path=${PIC_PATH:/root/lottery-system/pic}
spring.web.resources.static-locations=classpath:/static/,file:${pic.local-path}
```

### 4.5 邮件配置
```properties
# 邮件配置
spring.mail.host=${MAIL_HOST:smtp.163.com}
spring.mail.username=${MAIL_USERNAME:your_email@163.com}
spring.mail.password=${MAIL_PASSWORD:your_mail_password}
spring.mail.default-encoding=UTF-8
```

### 4.6 短信配置
```properties
# 短信配置
sms.access-key-id=${SMS_ACCESS_KEY_ID:your_access_key_id}
sms.access-key-secret=${SMS_ACCESS_KEY_SECRET:your_access_key_secret}
sms.sign-name=${SMS_SIGN_NAME:your_sign_name}
```

## 五、数据库设计

### 5.1 核心表结构

#### 5.1.1 用户表 (user)
```sql
CREATE TABLE `user` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT comment '主键',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP comment '创建时间',
  `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON update CURRENT_TIMESTAMP comment '更新时间',
  `user_name` varchar(255) NOT NULL comment '用户姓名',
  `email` varchar(255) NOT NULL comment '邮箱',
  `phone_number` varchar(255) NOT NULL comment '手机号',
  `password` varchar(255) NULL DEFAULT NULL comment '登录密码',
  `identity` varchar(255) NOT NULL comment '用户身份',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uk_email`(`email`(30)),
  UNIQUE INDEX `uk_phone_number`(`phone_number`(11))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci;
```

#### 5.1.2 活动表 (activity)
```sql
CREATE TABLE `activity` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT comment '主键',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP comment '创建时间',
  `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON update CURRENT_TIMESTAMP comment '更新时间',
  `activity_name` varchar(255) NOT NULL comment '活动名称',
  `description` varchar(255) NOT NULL comment '活动描述',
  `status` varchar(255) NOT NULL comment '活动状态',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci;
```

#### 5.1.3 奖品表 (prize)
```sql
CREATE TABLE `prize` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT comment '主键',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP comment '创建时间',
  `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON update CURRENT_TIMESTAMP comment '更新时间',
  `name` varchar(255) NOT NULL comment '奖品名称',
  `description` varchar(255) NULL DEFAULT NULL comment '奖品描述',
  `price` decimal(10, 2) NOT NULL comment '奖品价值',
  `image_url` varchar(2048) NULL DEFAULT NULL comment '奖品展示图',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci;
```

#### 5.1.4 活动奖品关联表 (activity_prize)
```sql
CREATE TABLE `activity_prize` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT comment '主键',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP comment '创建时间',
  `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON update CURRENT_TIMESTAMP comment '更新时间',
  `activity_id` bigint NOT NULL comment '活动id',
  `prize_id` bigint NOT NULL comment '活动关联的奖品id',
  `prize_amount` bigint NOT NULL DEFAULT 1 comment '关联奖品的数量',
  `prize_tiers` varchar(255) NOT NULL comment '奖品等级',
  `status` varchar(255) NOT NULL comment '活动奖品状态',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uk_a_p_id`(`activity_id`, `prize_id`),
  INDEX `idx_activity_id`(`activity_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci;
```

#### 5.1.5 活动用户关联表 (activity_user)
```sql
CREATE TABLE `activity_user` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT comment '主键',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP comment '创建时间',
  `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON update CURRENT_TIMESTAMP comment '更新时间',
  `activity_id` bigint NOT NULL comment '活动时间',
  `user_id` bigint NOT NULL comment '圈选的用户id',
  `user_name` varchar(255) NOT NULL comment '用户名',
  `status` varchar(255) NOT NULL comment '用户状态',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uk_a_u_id`(`activity_id`, `user_id`),
  INDEX `idx_activity_id`(`activity_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci;
```

#### 5.1.6 中奖记录表 (winning_record)
```sql
CREATE TABLE `winning_record` (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT comment '主键',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP comment '创建时间',
  `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON update CURRENT_TIMESTAMP comment '更新时间',
  `activity_id` bigint NOT NULL comment '活动ID',
  `activity_name` varchar(255) NOT NULL comment '活动名称',
  `prize_id` bigint NOT NULL comment '奖品ID',
  `prize_name` varchar(255) NOT NULL comment '奖品名称',
  `prize_tier` varchar(255) NOT NULL comment '奖品等级',
  `winner_id` bigint NOT NULL comment '中奖者ID',
  `winner_name` varchar(255) NOT NULL comment '中奖者名称',
  `winner_email` varchar(255) NOT NULL comment '中奖者邮箱',
  `winner_phone_number` varchar(255) NOT NULL comment '中奖者手机号',
  `winning_time` datetime NOT NULL comment '中奖时间',
  PRIMARY KEY (`id`),
  INDEX `idx_activity_id`(`activity_id`),
  INDEX `idx_prize_id`(`prize_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci;
```

### 5.2 索引设计
- **主键索引**: 所有表都有自增主键
- **唯一索引**: 防止重复数据（邮箱、手机号、关联关系）
- **普通索引**: 优化查询性能（活动ID、奖品ID）

## 六、核心设计模式

### 6.1 责任链模式
**文件**: `service/activitystatus/`

**应用场景**: 活动状态管理

**设计思路**:
- 将活动、奖品、用户的状态更新拆分为独立的操作类
- 通过责任链模式串联各个操作
- 支持灵活的状态转换和回滚

**核心类**:
- `ActivityStatusManager` - 状态管理器
- `AbstractActivityOperator` - 抽象操作类
- `ActivityOperator` - 活动操作
- `PrizeOperator` - 奖品操作
- `UserOperator` - 用户操作

### 6.2 策略模式
**应用场景**: 不同身份用户的登录方式

**实现方式**:
- 密码登录策略
- 短信登录策略

### 6.3 单例模式
**应用场景**: 工具类的实例管理

**实现类**:
- `JacksonUtil` - JSON 序列化工具
- `RedisUtil` - Redis 操作工具

### 6.4 工厂模式
**应用场景**: 状态转换

**实现方式**:
- 根据当前状态和目标状态，选择合适的转换策略

## 七、核心工具类

### 7.1 JacksonUtil
**功能**: JSON 序列化和反序列化

**核心配置**:
```java
OBJECT_MAPPER.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
OBJECT_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
OBJECT_MAPPER.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
```

**主要方法**:
- `writeValueAsString(Object)` - 对象转 JSON 字符串
- `readValue(String, Class)` - JSON 字符串转对象
- `readListValue(String, Class)` - JSON 字符串转 List

### 7.2 RedisUtil
**功能**: Redis 缓存操作

**主要方法**:
- `set(String, String)` - 设置值
- `set(String, String, Long)` - 设置值并设置过期时间
- `get(String)` - 获取值
- `delete(String...)` - 删除值
- `deleteKeys(String pattern)` - 按模式删除多个 key
- `hasKey(String)` - 判断 key 是否存在

### 7.3 JWTUtil
**功能**: JWT 令牌生成和验证

**主要方法**:
- `createToken(Long userId, String identity)` - 生成令牌
- `parseToken(String token)` - 解析令牌
- `isTokenExpired(String token)` - 判断令牌是否过期

### 7.4 MailUtil
**功能**: 邮件发送

**主要方法**:
- `sendSampleMail(String, String, String)` - 发送简单邮件

### 7.5 SMSUtil
**功能**: 短信发送

**主要方法**:
- `sendMessage(String, String, String)` - 发送短信

### 7.6 CaptchaUtil
**功能**: 验证码生成

**主要方法**:
- `generateCaptcha()` - 生成验证码图片

## 八、异常处理

### 8.1 异常体系
```
Exception (基类)
├── ControllerException (控制器异常)
└── ServiceException (服务异常)
```

### 8.2 全局异常处理
**文件**: `controller/handler/GlobalExceptionHandler.java`

**处理异常**:
- `ControllerException` - 返回控制器错误码
- `ServiceException` - 返回服务错误码
- 其他异常 - 返回通用错误码

### 8.3 错误码定义
**文件**:
- `errorcode/ControllerErrorCodeConstants.java` - 控制器错误码
- `errorcode/ServiceErrorCodeConstants.java` - 服务错误码
- `errorcode/GlobalErrorCodeConstants.java` - 全局错误码

## 九、安全机制

### 9.1 JWT 认证
**实现方式**:
- 用户登录成功后生成 JWT 令牌
- 前端在请求头中携带令牌
- 拦截器验证令牌有效性

**令牌内容**:
```json
{
  "identity": "ADMIN/NORMAL",
  "id": 用户ID,
  "iat": 签发时间,
  "exp": 过期时间
}
```

### 9.2 登录拦截器
**文件**: `common/interceptor/LoginInterceptor.java`

**拦截逻辑**:
1. 从请求头获取 `user_token`
2. 验证令牌有效性
3. 判断令牌是否过期
4. 验证通过则放行，否则返回 401

**放行路径**:
- 静态资源（`/**/*.html`, `/css/**`, `/js/**`, `/pic/**`）
- 登录接口（`/**/login`, `/user/register`）
- 验证码接口（`/user/verification-code/send`）
- 中奖记录查询（`/winning-records/show`）

### 9.3 密码加密
**文件**: `dao/handler/EncryptTypeHandler.java`

**加密方式**:
- 使用 AES 加密手机号
- 存储时加密，查询时解密

## 十、消息队列

### 10.1 RabbitMQ 配置
**文件**: `common/config/DirectRabbitConfig.java`

**队列配置**:
- **普通队列**: `DirectQueue`
- **死信队列**: `DlxDirectQueue`
- **交换机**: `DirectExchange`
- **路由键**: `DirectRouting`

**死信机制**:
- 消息处理失败后进入死信队列
- 支持失败重试（最多 5 次）

### 10.2 消息消费者
**文件**: `service/mq/MqReceiver.java`

**处理流程**:
1. 接收 MQ 消息
2. 反序列化为 `DrawPrizeParam`
3. 校验抽奖请求
4. 状态扭转（活动、奖品、用户）
5. 保存中奖记录
6. 缓存中奖记录
7. 发送中奖通知（异步）

**异常处理**:
- 捕获异常后执行回滚
- 恢复活动、奖品、用户状态
- 删除已保存的中奖记录
- 抛出异常触发重试

## 十一、前端页面

### 11.1 页面列表
| 页面 | 功能 | 路径 |
|------|------|------|
| 登录页 | 用户登录 | `/blogin.html` |
| 注册页 | 用户注册 | `/register.html` |
| 活动列表 | 查看活动 | `/activities-list.html` |
| 创建活动 | 创建抽奖活动 | `/create-activity.html` |
| 奖品列表 | 查看奖品 | `/prizes-list.html` |
| 创建奖品 | 添加奖品 | `/create-prizes.html` |
| 用户列表 | 查看用户 | `/user-list.html` |
| 创建用户 | 添加用户 | `/create-activity.html` |
| 抽奖页 | 执行抽奖 | `/draw.html` |

### 11.2 抽奖页面功能
**文件**: `static/draw.html`

**核心功能**:
- 显示活动信息和奖品列表
- 随机抽取中奖者
- 闪烁动画效果
- 显示中奖名单
- 分享抽奖结果

**抽奖流程**:
1. 加载活动详情和奖品列表
2. 点击"开始抽奖"按钮
3. 显示闪烁动画
4. 随机抽取中奖者
5. 调用后端抽奖接口
6. 显示中奖名单
7. 点击"下一步"进入下一个奖项

## 十二、部署说明

### 12.1 环境要求
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- RabbitMQ 3.8+

### 12.2 配置文件
根据环境选择配置文件：
- `application.properties` - 主配置
- `application-dev.properties` - 开发环境
- `application-test.properties` - 测试环境

### 12.3 启动步骤
1. 导入数据库：执行 `lottery_system.sql`
2. 修改配置：修改 `application-dev.properties`
3. 启动 Redis：确保 Redis 服务运行
4. 启动 RabbitMQ：确保 MQ 服务运行
5. 运行应用：`mvn spring-boot:run`

### 12.4 访问地址
- 前端页面：`http://localhost:8080/draw.html`
- 后端接口：`http://localhost:8080/`

## 十三、常见问题

### 13.1 中奖时间显示为 null
**原因**: 日期序列化/反序列化配置不一致

**解决方案**:
1. 统一日期格式：`yyyy-MM-dd HH:mm:ss`
2. 配置全局 ObjectMapper
3. 为 Date 字段添加 `@JsonFormat` 注解
4. 配置 RabbitMQ 消息转换器
5. 显式指定 MyBatis 查询字段

详见：[中奖时间缓存问题修复说明文档.md](./中奖时间缓存问题修复说明文档.md)

### 13.2 消息队列消费失败
**原因**: 消息处理异常或数据校验失败

**解决方案**:
1. 检查日志确认具体错误
2. 验证活动、奖品、用户状态
3. 确认数据库连接正常
4. 检查死信队列是否有消息

### 13.3 缓存数据不一致
**原因**: 缓存未及时更新

**解决方案**:
1. 调用 `/clear-cache` 接口清除缓存
2. 重启应用清空所有缓存
3. 检查 Redis 连接是否正常

## 十四、优化建议

### 14.1 性能优化
1. **数据库优化**
   - 添加合适的索引
   - 使用分页查询
   - 避免 `SELECT *`

2. **缓存优化**
   - 合理设置过期时间
   - 使用多级缓存
   - 缓存热点数据

3. **异步优化**
   - 使用线程池处理耗时操作
   - MQ 异步处理消息
   - 异步发送通知

### 14.2 安全优化
1. **密码加密**
   - 使用更安全的加密算法
   - 定期更换密钥

2. **令牌管理**
   - 合理设置过期时间
   - 实现令牌刷新机制

3. **接口安全**
   - 添加接口限流
   - 防止 SQL 注入
   - 参数校验

### 14.3 代码优化
1. **代码规范**
   - 统一代码风格
   - 添加必要的注释
   - 遵循命名规范

2. **异常处理**
   - 完善异常信息
   - 统一异常处理
   - 记录详细日志

3. **日志管理**
   - 合理设置日志级别
   - 避免敏感信息泄露
   - 定期清理日志文件

## 十五、总结

本抽奖系统是一个功能完善、架构清晰的企业级应用，具有以下特点：

1. **技术先进**: 使用 Spring Boot 3.x、Java 17 等最新技术
2. **架构清晰**: 采用分层架构，职责明确
3. **设计合理**: 使用多种设计模式，代码可维护性强
4. **功能完善**: 支持用户、活动、奖品、抽奖等完整功能
5. **性能优化**: 使用缓存、消息队列、异步处理等技术
6. **安全可靠**: JWT 认证、密码加密、异常处理等安全机制

## 十六、环境变量配置说明

### 16.1 配置占位符说明
文档中的配置使用了环境变量占位符，格式为 `${变量名:默认值}`，实际部署时需要设置相应的环境变量。

### 16.2 环境变量列表

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| DB_USERNAME | 数据库用户名 | root |
| DB_PASSWORD | 数据库密码 | your_password |
| REDIS_HOST | Redis 主机地址 | localhost |
| REDIS_PORT | Redis 端口 | 6379 |
| RABBITMQ_HOST | RabbitMQ 主机地址 | localhost |
| RABBITMQ_PORT | RabbitMQ 端口 | 5672 |
| RABBITMQ_USERNAME | RabbitMQ 用户名 | admin |
| RABBITMQ_PASSWORD | RabbitMQ 密码 | your_password |
| PIC_PATH | 图片存储路径 | /root/lottery-system/pic |
| MAIL_HOST | 邮件服务器地址 | smtp.163.com |
| MAIL_USERNAME | 邮件用户名 | your_email@163.com |
| MAIL_PASSWORD | 邮件密码 | your_mail_password |
| SMS_ACCESS_KEY_ID | 阿里云短信 AccessKey ID | your_access_key_id |
| SMS_ACCESS_KEY_SECRET | 阿里云短信 AccessKey Secret | your_access_key_secret |
| SMS_SIGN_NAME | 阿里云短信签名 | your_sign_name |

### 16.3 环境变量设置方式

#### 方式一：命令行设置（Linux/Mac）
```bash
export DB_USERNAME=root
export DB_PASSWORD=your_password
export REDIS_HOST=localhost
export REDIS_PORT=6379
export RABBITMQ_HOST=localhost
export RABBITMQ_PORT=5672
export RABBITMQ_USERNAME=admin
export RABBITMQ_PASSWORD=your_password
export PIC_PATH=/root/lottery-system/pic
export MAIL_HOST=smtp.163.com
export MAIL_USERNAME=your_email@163.com
export MAIL_PASSWORD=your_mail_password
export SMS_ACCESS_KEY_ID=your_access_key_id
export SMS_ACCESS_KEY_SECRET=your_access_key_secret
export SMS_SIGN_NAME=your_sign_name
```

#### 方式二：IDEA 设置
在 Run Configuration 中添加 Environment Variables：
```
DB_USERNAME=root
DB_PASSWORD=your_password
REDIS_HOST=localhost
...
```

#### 方式三：Docker 设置
```yaml
version: '3'
services:
  lottery-system:
    image: lottery-system:latest
    environment:
      - DB_USERNAME=root
      - DB_PASSWORD=your_password
      - REDIS_HOST=redis
      - REDIS_PORT=6379
      - RABBITMQ_HOST=rabbitmq
      - RABBITMQ_PORT=5672
      - RABBITMQ_USERNAME=admin
      - RABBITMQ_PASSWORD=your_password
      - PIC_PATH=/app/pic
      - MAIL_HOST=smtp.163.com
      - MAIL_USERNAME=your_email@163.com
      - MAIL_PASSWORD=your_mail_password
      - SMS_ACCESS_KEY_ID=your_access_key_id
      - SMS_ACCESS_KEY_SECRET=your_access_key_secret
      - SMS_SIGN_NAME=your_sign_name
```

#### 方式四：application.properties 直接设置
如果不使用环境变量，可以直接在 `application-dev.properties` 中设置实际值：
```properties
# 数据库配置
spring.datasource.username=root
spring.datasource.password=your_actual_password

# Redis 配置
spring.data.redis.host=localhost
spring.data.redis.port=6379

# RabbitMQ 配置
spring.rabbitmq.host=localhost
spring.rabbitmq.username=admin
spring.rabbitmq.password=your_actual_password

# 文件上传配置
pic.local-path=/root/lottery-system/pic

# 邮件配置
spring.mail.username=your_email@163.com
spring.mail.password=your_actual_mail_password

# 短信配置
sms.access-key-id=your_actual_access_key_id
sms.access-key-secret=your_actual_access_key_secret
sms.sign-name=your_actual_sign_name
```

### 16.4 安全注意事项
1. **不要将敏感信息提交到版本控制系统**
   - 使用环境变量或配置文件
   - 配置文件添加到 `.gitignore`

2. **生产环境使用强密码**
   - 数据库密码使用复杂密码
   - RabbitMQ 密码使用复杂密码
   - 邮件密码使用授权码而非登录密码

3. **定期更换密钥**
   - 阿里云 AccessKey 定期更换
   - 数据库密码定期更换

4. **使用密钥管理工具**
   - Docker Secrets
   - Kubernetes Secrets
   - Vault 等

