# 生产级代码开发框架（frame）

一套面向微服务生产环境的 Java 开发框架：统一网关与服务端的 API 契约、错误码与国际化、全链路灰度与泳道、影子库与全链路压测、无损上下线与优雅停机、消息最终一致、插件热插拔、注解式 WebSocket、接口文档聚合与启动加速。

- 版本：`1.0.0-SNAPSHOT`
- 技术体系：Spring Boot 2.x + Spring Cloud（`javax.*` 体系），JDK 8+
- 组织坐标：`io.github.hyfsy`，父工程 `frame-dependencies`
- 仓库：`git@github.com:hyfsy/frame-parent.git`（分支 `master`）

> 各子模块的实现细节与完整用法见对应模块的 `README.md`，本文件负责整体导览、模块职责与快速上手。

## 目录

1. [核心特性](#核心特性)
2. [模块总览](#模块总览)
3. [模块依赖关系](#模块依赖关系)
4. [快速开始](#快速开始)
5. [常用能力示例](#常用能力示例)
6. [配置项速查](#配置项速查)
7. [示例工程](#示例工程)
8. [目录结构](#目录结构)
9. [开发约定与说明](#开发约定与说明)
10. [相关文档](#相关文档)

## 核心特性

| 能力 | 说明 | 所在模块 |
| --- | --- | --- |
| 统一 API 契约 | `ApiResultV4` / `PageResponseV2` / `Status`，业务码与数据分离，分页结构统一 | frame-api |
| 错误码体系 | `ErrorCode` 枚举 + `BusinessException` / `ApiException`，全局异常自动翻译为统一响应 | frame-api / frame-core |
| 参数校验整合 | `@Valid` 校验失败自动映射为错误码，支持字段级 payload 注册 | frame-core |
| 国际化 | 默认 `ResourceBundle`，可切换到 Nacos 配置或 JDBC 消息表，支持热更新 | frame-core |
| GET 请求带 body | `@RequestParamBody` 支持 GET/DELETE 用对象接收参数，并自动处理特殊字符转义 | frame-api / frame-core |
| 全链路灰度与泳道 | `tag` 通过链路头部透传（示例入口用 `X-R-D`，底层为 `tag` / `appId` / `traceId` + `X-Frame-Baggage`），Feign / RestTemplate / Dubbo / 网关 / MQ 全链路染色与按泳道路由 | frame-route |
| 服务治理 | 流量泳道、区域（zone）优先、限流熔断、鉴权、动态条件匹配、配置下发 | frame-route |
| 无损上下线 | 就绪状态、预热、延迟摘流、优雅停机、连接保活通知 | frame-route |
| 影子能力（压测） | 影子库、影子缓存（Redis）、影子 MQ、影子定时任务、影子日志隔离 | frame-route |
| 消息统一抽象 | `MQClient` 统一 RocketMQ / RabbitMQ 发送、异步、顺序、延迟、批量、RPC 回执 | frame-message |
| 消息事务 | `@MessageTransactional` 声明式事务消息，半消息 + 本地事务回查，支持表模式最终一致 | frame-message |
| 插件热插拔 | SPI + `frame-plugin.config` 描述的插件体系，支持 Controller / AOP / SQL / 自启动四类插件 | frame-plugin |
| 灰度开关 | 兼容 ahas-switch-client 语义的 Nacos 开关，支持命名空间、标签灰度、变更监听与回调、管理 API | frame-switch |
| 注解式 WebSocket | `@WebSocketController` / `@WebSocketMapping`，同时支持 WebMvc 与 WebFlux，网关统一接入与重连 | frame-websocket |
| 接口文档聚合 | 基于 springdoc，网关聚合多服务文档，兼容 Knife4j UI | frame-api-docs |
| 启动加速 | 异步 Bean 初始化（自动挡/手动挡），缩短应用启动耗时 | frame-init |
| 数据访问扩展 | MyBatis-Plus 通用字段填充、多租户、数据权限、统一分页、Mapper 扫描 | frame-database |

## 模块总览

| 模块 | 职责 | 状态 |
| --- | --- | --- |
| `frame-api` | 契约层：DTO、统一响应、分页模型、错误码、业务异常、i18n 接口、领域模型基类、MapStruct 转换器约定 | 稳定 |
| `frame-common` | 通用基础设施：链路上下文（TTL）、线程工厂、反射工具、SPI 加载、增强（Enhance）元模型、日志与异常工具 | 稳定 |
| `frame-core` | Spring 自动装配核心：异常处理（MVC/WebFlux）、校验、i18n（Nacos/JDBC）、`@RequestParamBody` 解析、Feign 查询编码、领域事件、动态增强 | 稳定 |
| `frame-route` | 路由与治理：灰度染色、泳道、区域、限流熔断、无损上下线、影子库/缓存/MQ/任务/日志、Mock、Nacos 元数据与 Dubbo/Feign/Ribbon/LoadBalancer/Gateway 适配 | 稳定（体量最大） |
| `frame-api-docs` | 接口文档：分组 OpenAPI、网关聚合文档、Knife4j 资源适配 | 稳定 |
| `frame-provided` | 编译期占位：为不便直接引入的外部 SDK 类型提供兜底定义（如 `SystemRuntimeException`、打印任务 `Task`） | 稳定 |
| `frame-plugin` | 插件体系：`frame-plugin-api`（扩展点）、`frame-plugin-core`（加载/生命周期/控制面）、`frame-plugin-client`（客户端与管理 API 常量）及多个 demo | 稳定 |
| `frame-init` | 启动加速：`spring.rhino-boot-turbo` 异步初始化 Bean，支持 include/exclude/skip-wait | 稳定 |
| `frame-message` | 消息：统一 `MQClient`、监听注解、事务消息、精确一次消费、RabbitMQ 拓扑规范 | 稳定 |
| `frame-switch` | 灰度开关：`@Switch` / `@AppSwitch` 声明配置，Nacos `switch.yaml` 下发，`/v4/switch` 管理接口 | 稳定 |
| `frame-database` | MyBatis-Plus 扩展：`BaseDO`、`CommonPage`、多租户与数据权限插件、类型处理器、SQL 注入器 | 孵化 |
| `frame-websocket` | 注解式 WebSocket：协议/编解码、拦截器、会话模型、网关桥接、优雅重连 | 孵化 |
| `frame-route-incubator-websocket` | WebSocket 场景下的路由上下文传递（MVC 与 WebFlux） | 孵化 |
| `frame-examples` | 示例工程集合，演示各模块在生产中的典型用法 | 示例 |

## 模块依赖关系

```
frame-common
├── frame-api ──────────────┐
│   ├── frame-core ─────────┤
│   ├── frame-database      │
│   └── frame-websocket     │
├── frame-message ──────────┤
└── frame-provided ─────────┤
                            └── frame-route ──> frame-switch
                                   └── frame-route-incubator-websocket

frame-api-docs   独立（springdoc）
frame-init       独立（Bean 初始化编排）
frame-plugin     独立（api / core / client 三段）
frame-examples   依赖上述全部能力
```

要点：

- `frame-api` 只承载契约，尽量不引入 Web 容器依赖，便于服务端、网关、客户端共用。
- `frame-core` 以 `spring.factories` 自动装配，引入即生效，无 `@EnableXxx` 心智负担。
- `frame-route` 依赖 `frame-common` / `frame-message` / `frame-provided`，命名空间沿用 `io.github.hyfsy.frame.core.route.*`。
- `frame-switch` 建立在 `frame-route` 之上，复用其标签（tag）与元数据能力。

## 快速开始

### 1. 环境准备

| 项 | 要求 |
| --- | --- |
| JDK | 8 及以上（与 Spring Boot 2.x 匹配） |
| Maven | 3.6+ |
| 父 POM | `io.github.hyfsy:frame-dependencies:1.0.0-SNAPSHOT` 需先安装到本地仓库或私服（本仓库不包含该工程） |
| 中间件 | 按需：Nacos、MySQL、Redis、RocketMQ、RabbitMQ（示例工程使用） |

### 2. 构建

```bash
git clone git@github.com:hyfsy/frame-parent.git
cd frame-parent

# 安装全部模块（示例模块会一并编译）
mvn clean install -DskipTests
```

> 若本地缺少父工程 `frame-dependencies`，先在对应工程目录执行一次 `mvn install`，否则 `frame-parent` 及其子模块无法解析依赖版本。

### 3. 引入依赖

按场景选择，不必全量引入：

```xml
<!-- 普通业务服务：契约 + 自动装配核心 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-api</artifactId>
</dependency>
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-core</artifactId>
</dependency>

<!-- 接口文档（可选，需自行引入对应 UI starter） -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-api-docs</artifactId>
</dependency>

<!-- 消息（可选，按 MQ 选型再引入 rocketmq / amqp starter） -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-message</artifactId>
</dependency>

<!-- 网关服务：路由治理 + 文档聚合 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-route</artifactId>
</dependency>

<!-- 全链路灰度场景：路由 + 灰度开关 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-switch</artifactId>
</dependency>

<!-- 数据访问扩展 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-database</artifactId>
</dependency>

<!-- 插件体系 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-plugin-core</artifactId>
</dependency>
```

### 4. 启动示例

示例工程依赖本地中间件，跑通前请先准备 Nacos、MySQL 等环境：

```bash
# 网关（默认 8088）
mvn -pl frame-examples/frame-gateway spring-boot:run

# 业务服务（默认 8080，服务名 demo-service）
mvn -pl frame-examples/frame-service spring-boot:run
```

## 常用能力示例

### 统一响应结构

```java
@GetMapping("/user/{id}")
public ApiResultV4<UserDTO> get(@PathVariable Long id) {
    return Response.success(userService.get(id));   // Response 是单对象场景的泛型实现
}

// 分页：查询参数继承 PageQueryV2（默认 pageNum=1、pageSize=10）
public class UserPageQuery extends PageQueryV2 {
    private String keyword;
}

// 分页：推荐 PageResponseV2（PageResponse 已标记 @Deprecated）
@GetMapping("/users")
public PageResponseV2<UserDTO> page(UserPageQuery query) {
    return PageResponseV2.success(list, total, query.getPageNum(), query.getPageSize());
}
```

- `ApiResultV4<T>` 是基类，统一携带 `apiId`、`status`（`success` / `errorCode` / `errorMessage` / `errorInfo`）、`data`。
- 常用子类：`Response`（单对象）、`ListResponse`（列表）、`PageResponse` / `PageResponseV2`（分页，额外携带 `pageNum` / `pageSize` / `total`）。
- 失败响应使用 `failed(ErrorCode, ...)`，`errorInfo` 按当前语言从 `I18N` 翻译。

### 错误码与异常

```java
public enum UserErrorCode implements ErrorCode {
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已停用");

    private final int code;
    private final String msg;

    UserErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }
}

// 业务代码直接抛业务异常，由全局异常处理翻译为统一响应
if (user == null) {
    throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
}
```

- `ErrorCode` 只要求 `int getCode()`、`String getMsg()`、`String name()`（枚举天然实现 `name()`）。
- 运行时动态错误码可用 `SimpleErrorCode`；框架自身错误见 `FrameErrorCode`（`INTERNAL_ERROR` / `BUSINESS_ERROR` / `PARAM_VALIDATE_ERROR`）。

`frame-core` 提供 `ApiExceptionControllerAdvice`（WebMvc）与 WebFlux 版本，并支持追踪场景下的 TraceId 回填；`ApiException` 用于接口层异常，`BusinessException` 用于业务语义异常。

### GET 请求用对象接收参数

```java
@GetMapping("/search")
public ApiResultV4<List<Item>> search(@RequestParamBody ItemQuery query) {
    return ListResponse.success(itemService.search(query));
}
```

- 适用于 GET / DELETE 这类无 body 的请求，把 query string 直接绑定为对象。
- `escape = true`（默认）会处理参数内的特殊字符，避免 JSON 序列化报错。
- 无匹配参数时返回空对象而非 `null`，业务侧可直接调用 getter。

### 参数校验

```java
public class UserCommand {
    @NotBlank(message = "用户名不能为空")
    private String name;
}

@PostMapping("/user")
public ApiResultV4<Long> create(@Valid @RequestBody UserCommand command) { ... }
```

校验失败时框架会把 `ConstraintViolation` 转换为错误码响应，可通过 `ErrorCodePayloadRegistry` 注册更细的字段级错误信息。

### 国际化

```yaml
frame:
  api:
    v4:
      i18n:
        enabled: true
        type: JDBC            # NONE / DEFAULT / NACOS / JDBC
        fail-on-message-not-found: false
```

- `DEFAULT`：`ResourceBundle` 资源文件。
- `NACOS`：从 Nacos 配置读取消息，支持热更新。
- `JDBC`：消息存表，支持运行时维护。
- 业务代码通过 `I18N` 取消息，错误码响应会按请求语言自动翻译。

### 全链路灰度（tag 染色与透传）

```bash
# 打上灰度标访问入口
curl -H 'X-R-D: {"tag":"hyf"}' http://localhost:8080/send/feign
```

- 入口按 `RouteDataBinder` 约定解析并写入 `RouteContext`（`RouteData`：`traceId` / `appId` / `tag`），对外透传的头部为 `tag`、`appId`、`traceId` 与 `X-Frame-Baggage`；示例工程入口统一用 `X-R-D` 封装这三个字段（`curl` 注释中的写法即来源于此）。
- 网关、Feign、RestTemplate、Dubbo、MQ 调用会自动携带这些头部，下游按标签选择实例；标签缺失时用本机标签兜底染色。
- 业务侧可读取上下文：

```java
RouteData data = RouteContext.get().getRouteData();
log.info("traceId={}, tag={}", data.getTraceId(), data.getTag());
```

- 自定义入口（如自有网关、消息触发）可直接绑定：

```java
RouteDataBinder.bind(headerProvider::getHeader);   // 解析 tag / appId / traceId 并绑定到当前上下文
```

- 结合 `frame-switch` 的 Nacos `switch.yaml` 按 `global` / 灰度标签分级下发配置。
- 泳道、区域、限流熔断等治理策略实现 `SwimmingLaneFilter`、`ServerPredicate` 等扩展点即可接入自有规则（参见 `frame-examples/frame-service/dep`）。

### 无损上下线

```yaml
frame:
  governance:
    lossless:
      enabled: true
```

开启后结合就绪状态（readiness）、预热（warmup）、延迟摘流（delay）与优雅停机（grace）完成滚动发布期间流量无损，网关侧会对 WebSocket 连接下发重连通知。

### 影子库与全链路压测

`frame-route` 的 `shadow` 包按中间件提供影子能力：数据库（Druid / Hikari / MyBatis-Plus / ShardingSphere 代理）、Redis（Jedis / Lettuce / Redisson 连接与 key 改写）、RabbitMQ / RocketMQ、Quartz / xxl-job、日志隔离，以及 Dubbo / Feign / WebMvc / WebFlux 的压测标（baffle）透传。

### 消息发送与监听

```java
// 发送：一个 MQClient 覆盖 RocketMQ / RabbitMQ
mqClient.send("t1", payload);
Future<?> future = mqClient.sendAsync("t1", payload);
Reply reply = mqClient.invoke("t4", payload, Reply.class);   // RPC 回执
mqClient.sendOrder("t1", payload, "orderKey");
mqClient.sendDelay("t1", payload, Duration.ofSeconds(5));
mqClient.sendBatch("t1", Arrays.asList(payload, payload));

// 监听：注解 + 方法，或实现 MQMessageListener / MQReplyMessageListener
@Component
public class DemoListener {
    @MessageListener(topic = "${spring.application.name}", type = "t1")
    public void onMessage(Payload payload) { ... }
}
```

事务消息只需在事务方法上加注解，业务代码零侵入：

```java
@Transactional(rollbackFor = Exception.class)
@MessageTransactional(processor = MessMessageTransactionProcessor.class)
public void addUser(Integer id, String name) { ... }
```

### 插件热插拔

- 扩展方：实现 `Plugin` 子接口（如 `ControllerPlugin`、`SimpleAopPlugin`、`FileSqlPlugin`、`BootablePlugin`），提供 `META-INF/services` 与 `frame-plugin.config`。
- 使用方：引入 `frame-plugin-core`，把插件 jar 放入 `~/.plugins`（或 `frame.plugin.load-dir`），启动即加载。
- 控制面 API 默认 `/api/v4/plugin/**`（可由 `frame.plugin.api-path` 调整），支持启停、升级、回滚与状态监听（`StatusListener`）。

### 灰度开关

开关注解来自 ahas-switch-client（`@Switch`、`@AppSwitch`、`@NameSpace`），`frame-switch` 负责把它们与 Nacos 配置中心、服务标签打通：

```java
import com.alibaba.csp.ahas.switchcenter.anotation.Switch;
import com.taobao.csp.switchcenter.annotation.AppSwitch;
import com.taobao.csp.switchcenter.annotation.NameSpace;

@NameSpace(nameSpace = "test")
@Switch
public class TestSwitch {
    @AppSwitch(des = "测试配置", callback = TestSwitchCallback.class)
    public static boolean gray = false;

    @AppSwitch(des = "list 测试配置")
    public static List<Object> list = new ArrayList<>();
}
```

本地只需声明服务名与标签，配置从 Nacos 拉取：

```properties
spring.application.name=demo-service
spring.cloud.nacos.discovery.metadata.tag=gray
```

Nacos `switch.yaml` 中按「应用名 → 标签名 → 命名空间.字段名」下发，`global` 标签对该应用所有实例生效，具体标签只对带该标签的实例生效；管理接口默认 `/v4/switch`（`view` / `list` / `get` / `set` / `add` / `remove` / `monitor`），变更可通过 `@SwitchListener` 或 `SwitchCallback` 监听。

### 注解式 WebSocket

```java
@WebSocketController
public class DemoWebSocket {

    @WebSocketMapping("/hello")
    public String hello(String name) {
        return "hello " + name;
    }
}
```

- 需显式开启：服务侧 `frame.websocket.enabled=true`，网关侧再加 `frame.websocket.gateway.enabled=true`。
- 同时支持 WebMvc 与 WebFlux 两种运行时。
- 网关模式通过 `frame.websocket.gateway.service-name-mappings` 把真实服务名映射成对外别名（客户端用别名建连），网关再转发到服务侧的 WS 端点。
- 支持子协议 `api-v1`、编解码（Jackson / FastJson）、消息拦截器与连接优雅迁移。

### 接口文档聚合

```yaml
# 普通服务：/swagger-ui.html、/v3/api-docs
# 网关：/v3/api-docs/{SERVICE_NAME} 聚合各服务文档
```

引入 `frame-api-docs` 后再按需引入 `springdoc-openapi-ui`（WebMvc）或 `springdoc-openapi-webflux-ui`（网关），也可替换为 `knife4j-springdoc-ui`，访问 `/doc.html`。

### 启动加速

```yaml
spring:
  rhino-boot-turbo:
    enabled: true
    auto-mode: true            # 自动挡；false 时按 include / exclude 手动指定
    pool-size: 16
    queue-size: 2000
    wait-timeout-millis: 60000
    skip-wait: []              # 不等待异步初始化完成的 bean
    active-profiles: [default, dev, test]
```

### 数据访问扩展

```java
@EnableMybatisMapperScan("io.github.hyfsy.**.mapper")
public class DemoApplication { ... }

// Mapper 继承兼容版 BaseMapper
@Mapper
public interface UserMapper extends BaseMapper<UserDO> { ... }

// DO 继承 BaseDO：id、创建人/时间、修改人/时间、乐观锁版本、逻辑删除自动填充
public class UserDO extends BaseDO<UserDO> { ... }
```

多租户与数据权限以 MyBatis-Plus 插件形式提供，可通过 `mybatis-plus.plugins.tenant` / `data-permission` 开关与白名单控制。

## 配置项速查

| 前缀 | 作用 | 关键项 |
| --- | --- | --- |
| `frame.api.v4` | API 契约能力开关 | `enabled`、`validation.enabled`、`i18n.type` |
| `frame.route` | 路由总开关 | `enabled` |
| `frame.governance.*` | 治理策略 | `lossless.enabled`、泳道、区域、限流熔断、MQ 灰度 |
| `frame.message.rabbitmq` | RabbitMQ 适配 | `root-exchange-name`、`delayed-plugin-enabled` |
| `frame.switch` | 灰度开关 | `data-id`、`global-config-tag`、`api-path` |
| `frame.plugin` | 插件 | `enabled`、`load-dir`、`api-path`、`max-history` |
| `frame.websocket` | WebSocket | `enabled`、`api-path`、`gateway.*` |
| `spring.rhino-boot-turbo` | 启动加速 | `enabled`、`auto-mode`、`include` / `exclude` / `skip-wait` |
| `mybatis-plus.plugins` | 数据访问扩展 | `tenant.enabled`、`data-permission.enabled` |

## 示例工程

| 工程 | 说明 |
| --- | --- |
| `frame-gateway` | 网关示例（8088）：路由、WebSocket 网关映射、文档聚合 |
| `frame-service` | 综合业务服务（8080）：MQ 收发、事务消息、Feign 透传、治理与开关 |
| `frame-service2` | MyBatis-Plus Mapper 与治理配置发布示例 |
| `frame-service3` | 动态增强 / 热更新（Enhance、CGLib）与接口示例 |
| `frame-service5` | 多 Nacos 注册中心接入 |
| `frame-service-war` | WAR 打包部署方式 |
| `frame-mq-provider` / `frame-mq-consumer` | 消息生产与消费独立示例 |
| `frame-dubbo` | Dubbo 提供者 / 消费者 / API 三段式示例，含标签路由 |
| `frame-center` | 跨注册中心服务转发（一个中心代理多个 Nacos） |
| `frame-imd` | 抓包与加解密等工具类示例（MITM、xxtea、pako） |
| `frame-javaparser` | JavaParser / JavaPoet 代码生成示例 |
| `frame-backup` | Git 采集工具示例 |
| `frame-ai` | AI 对话接入示例（Anthropic / zai-sdk） |

## 目录结构

```
frame-parent
├── frame-api                     契约：DTO、响应、错误码、i18n、领域模型
├── frame-common                  通用：链路上下文、反射、SPI、增强元模型
├── frame-core                    自动装配：异常、校验、i18n、GET body、领域事件
├── frame-route                   路由治理：灰度/泳道/影子/无损/多注册中心
├── frame-api-docs                springdoc 文档聚合 + Knife4j 适配
├── frame-provided                外部依赖编译期占位
├── frame-plugin                  插件体系（api / client / core + demo）
├── frame-init                    启动加速
├── frame-message                 消息统一抽象（RocketMQ / RabbitMQ）
├── frame-switch                  灰度开关（Nacos）
├── frame-database                MyBatis-Plus 扩展（孵化）
├── frame-websocket               注解式 WebSocket（孵化）
├── frame-route-incubator-websocket  WebSocket 路由上下文（孵化）
├── frame-examples                示例工程集合
├── pom.xml                       聚合 POM（模块清单 + 依赖版本管理）
└── README.md
```

## 开发约定与说明

- **命名空间**：基础类位于 `io.github.hyfsy.frame.*`；`frame-route` 因历史原因沿用 `io.github.hyfsy.frame.core.route.*`。
- **模块状态**：`frame-database`、`frame-websocket`、`frame-route-incubator-websocket` 处于孵化阶段，接口可能调整，生产接入前请评估。
- **父 POM**：版本统一由 `frame-dependencies` 管理，本仓库只覆盖少量需要降级的依赖（如 `mybatis-plus`、`redisson`、`groovy`、`cglib`）。
- **示例依赖中间件**：示例工程默认连接本地 Nacos / MySQL / RocketMQ / RabbitMQ，未启动中间件时无法整体跑通。
- **提交规范**：主分支为 `master`，改动请以模块为单位提交，避免跨模块混提。

## 相关文档

| 文档 | 内容 |
| --- | --- |
| [`frame-message/README.md`](frame-message/README.md) | RocketMQ / RabbitMQ 配置、拓扑规范、监听器四种写法、事务消息与最佳实践 |
| [`frame-plugin/README.md`](frame-plugin/README.md) | 插件制作、扩展、接入、事件监听、热刷新与管理 API |
| [`frame-switch/README.md`](frame-switch/README.md) | 灰度开关配置登记、Nacos 下发、监听与回调、`/v4/switch` 接口清单 |
| [`frame-api-docs/README.md`](frame-api-docs/README.md) | 文档依赖组合、UI 访问路径、Knife4j 替换方式 |
| [`frame-examples/frame-center/README.md`](frame-examples/frame-center/README.md) | 跨注册中心转发的服务端与客户端配置 |
