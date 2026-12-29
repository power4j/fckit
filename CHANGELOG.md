# Changelog

本文件记录 FIST Kit 的用户可见变更。4.x（`com.power4j.fist4`，Spring Boot 4 线）自此文件顶部开始记录；下方 3.x 段落为历史归档。

格式基于 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/)，并遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [Unreleased]

## [4.0.2] - 2026-12-29

### Fixed

- 修复 MyBatis `BaseRepository` 构造查询和更新条件时借用数据库连接、普通查询默认启动事务的问题。内置写方法保留事务。升级前请为依赖原类级事务的自定义写方法显式声明事务，参见[升级说明](docs/public/develop/release-notes-4.x.md#402)。

## [4.0.1] - 2026-12-26

### Added

- 新增 `AuthRequestSnapshot`，在认证事件发布时于请求线程快照客户端地址、请求行、请求头、参数、Cookie 等只读请求元数据，供异步事件监听器安全读取。

### Changed

- 相对 4.0.0-rc4，升级 Redisson 至 `4.9.0`、MyBatis-Plus 至 `3.5.19`、Springdoc OpenAPI 至 `3.3.0`、Spring Boot Admin 至 `4.1.6`、OAuth 2.0 SDK 至 `11.39.1`。

### Deprecated

- `AbstractAuthEvent.getRequest()` 标记为废弃，异步监听器应改用 `AbstractAuthEvent.getRequestSnapshot()`；原始 `HttpServletRequest` 仅保留给请求线程内的同步监听器兼容使用。

## [4.0.0-rc3] - 2026-11-27

### Changed

- 依赖升级：mybatis-plus `3.5.18.1`（含全表校验绕过与租户拦截器越权两个安全修复）、mybatis-spring `4.1.0`、excel-spring-boot-starter `4.0.0`（底层 FastExcel 已捐 Apache 更名 Fesod，包名 `cn.idev.excel` → `org.apache.fesod.sheet`）。

### 升级注意

- 自定义了 MyBatis-Plus Repository 的应用：`CrudRepository` 从 `com.baomidou.mybatisplus.extension.repository` 迁移到 `com.baomidou.mybatisplus.spring.repository`，类 API 未变，调整 import 即可。
- 直接使用 FastExcel（cn.idev.excel）的应用：迁移到 `org.apache.fesod.sheet`，常用类（EasyExcel、AnalysisContext、AnalysisEventListener）API 延续。

## [4.0.0-rc2] - 2026-11-27

首个面向 Spring Boot 4 的公开预发布版本。完整变更清单见[发布说明](docs/public/develop/release-notes-4.x.md)与[应用迁移指南](docs/public/develop/migration-guide-4.x.md)。

### Changed

- 依赖升级：spring-boot-admin `4.1.5`、spring-javaformat `0.0.48`、guava `33.8.0-jre`、bouncycastle `1.87`、nimbusds `11.39`、commons-collections4 `4.6.0`、cyclonedx 插件 `2.9.3`、compiler 插件 `3.16.0`、jacoco `0.8.16`，构建与文档工作流组件升级。

## [4.0.0-rc1]

未发布：发布流水线配置期间版本被跳过，内容并入 rc2。

### Added

- `com.power4j.fist4` groupId 与 30 对 BOM 组件，Jasypt、SDE、Trace Context 采用 `spring-boot4-starter` 命名。
- 新增 `fist-jasypt-core` 和独立 Jasypt CLI，支持读取已有 `GMENC(...)` 配置密文。
- 新增 `fist-jasypt-spring-boot4-starter`，支持文件、显式原值及旧属性来源加载主密钥。
- 新增 `fist-trace-context-spring-boot4-starter`，支持 Servlet、WebFlux、Gateway 和 Feign 的请求追踪，并沿用 `fist.trace-context` 配置。
- SDE RestClient/WebClient 适配 Spring HTTP Service Clients，支持通过 `@SecureExchange` 传递请求级策略上下文；两种 HTTP Service 分组代理可用。
- 新增 `examples/fist-web-data-security/example-servlet`、`examples/fist-oauth2-server/example-authorization-server`、`examples/fist-jasypt`、`examples/fist-trace-context`、`examples/fist-sde` 组合示例。

### Changed

- 将 Spring Boot 和 Spring Cloud 构建矩阵升级到 `4.2.0` 和 `2026.0.0`。
- Servlet MVC JSON 路径采用 Jackson 3；OAuth2 JDBC 授权服务读写 mapper 均采用 Jackson 3。
- API 文档升级到 Springdoc `3.2.1`，使用 Swagger Core 3 和 Jackson 3；移除 Springfox。
- MyBatis Plus starter 切换为 `mybatis-plus-spring-boot4-starter`。
- OAuth2 自定义授权类型适配 Spring Authorization Server 的 `OAuth2TokenGenerator` 模型。
- 收窄发布父 POM 的生命周期继承：应用继续继承跨代依赖检查，自行配置格式检查、POM 扁平化、源码归档和 SBOM 生成。

### Fixed

- 恢复已删除的 `@InTenant`/`InTenantAspect` 租户注解入口和 `Breaker` 错误工具类，按 v3 原样保留 `@Deprecated`，恢复对应自动装配与国际化注入。
- 修复 `DataAutoConfiguration` 租户过滤器排序声明中失效的 Boot 4 安全自动配置包名。
- 修复 SDE 在 Spring Boot 4 中的 WebClient 自动配置，恢复新包 `WebClientCustomizer` 接入并移除 singleton Builder fallback。
- 恢复 Servlet 静态资源缺失时的 HTTP 404 和 `A9900` 错误响应。
- 修复网关使用 `lb://` 内省地址时的请求协议转换，保留服务发现及原始 URI 路径和查询。
- 修复网关入站与出站追踪头名称不同时可能重复生成请求 ID 的问题。
- 恢复 Jasypt 对 `GMENC(${cipher.payload})` 的解密支持。
- 恢复 `AbstractNodeIdxSupport.moveSubtree`，支持移动子树并维护闭包索引。

### Removed

- 移除 `fist-boot-apidoc` 的 Springfox 支持，API 文档扩展统一保留 SpringDoc 3 路径。
- 移除未实际使用的 Spring Cloud Alibaba BOM 和 `fist-cloud-rpc-feign` 的 Sentinel starter 依赖。
- 移除 Groovy、Spock、groovy-tables 和 gmavenplus 构建链路。
- OAuth2 JDBC 授权服务移除接收 `LobHandler` 的三参构造器及 row mapper 的 `setLobHandler`；自定义授权 provider 移除 `setRefreshTokenGenerator(Supplier<String>)`。

## [3.x 历史]

以下段落为 v3 线（`com.power4j.fist3`）历史归档，不再更新。

## [Unreleased]（v3）

### Added

- 恢复 `AbstractNodeIdxSupport.moveSubtree`，支持移动子树并维护闭包索引。
- 新增 `fist-jasypt-core` 和独立 Jasypt CLI，支持读取已有 `GMENC(...)` 配置密文。
- 新增 `fist-jasypt-spring-boot4-starter`，支持文件、显式原值及旧属性来源加载主密钥。

- 新增 `fist-trace-context-spring-boot4-starter`，支持 Servlet、WebFlux、Gateway 和 Feign 的请求追踪，并沿用 `fist.trace-context` 配置。

- 新增 `examples/fist-web-data-security/example-servlet`，提供 Web、Data、Security、API Doc starter 在 Spring Boot 4 Servlet 应用中的组合启动示例。
- 新增 `examples/fist-oauth2-server/example-authorization-server`，提供 OAuth2 Authorization Server 在 Spring Boot 4 中的 metadata 和 client credentials token 请求示例。
- 恢复 `examples/fist-trace-context` 的基础与扩展示例，使用 Spring Boot 4 Trace Context starter。

### Changed

- Web 自动配置不再注册旧的 Servlet 请求头 MDC filter。通过 `fist.trace-context.enabled=true` 启用追踪上下文。

- 将 Spring Boot 和 Spring Cloud 构建矩阵升级到 `4.2.0` 和 `2026.0.0`。
- OAuth2 Authorization Server 版本由 Spring Boot BOM 管理。API 文档升级到 Springdoc `3.2.1`，使用 Swagger Core 3 和 Jackson 3。
- Spring Boot 4 升级中为 SDE RestClient/WebClient 适配 Spring HTTP Service Clients，支持通过 HTTP service 接口方法上的 `@SecureExchange` 传递请求级策略上下文。
- Spring Boot 4 升级中适配 SDE boot starter 的 RestClient、WebClient、MockMvc 测试和 SDE 示例工程，Feign 示例迁移到 Spring Cloud OpenFeign 5 的 `FeignHttpMessageConverters`。
- Spring Boot 4 升级中将 `fist-boot-crud-mybatis` 的 MyBatis Plus starter 切换为 `mybatis-plus-spring-boot4-starter`，测试依赖切换为 `mybatis-plus-spring-boot4-starter-test`。
- 将 5 个 Groovy/Spock 测试迁移到 Java/JUnit 5。

### Fixed

- 恢复已删除的 `@InTenant`/`InTenantAspect` 租户注解入口和 `Breaker` 错误工具类，按 v3 原样保留 `@Deprecated`，恢复对应自动装配与国际化注入。
- 修复 `DataAutoConfiguration` 租户过滤器排序声明中失效的 Boot 4 安全自动配置包名。
- 修复 SDE 在 Spring Boot 4 中的 WebClient 自动配置，恢复新包 `WebClientCustomizer` 接入并移除 singleton Builder fallback，保留 Boot 的 prototype Builder、连接器、codec 和其他定制，避免重复挂载 SDE 过滤器。
- 收窄发布父 POM 的生命周期继承。应用继续继承跨代依赖检查，自行配置格式检查、POM 扁平化、源码归档和 SBOM 生成。
- 恢复 Servlet 静态资源缺失时的 HTTP 404 和 `A9900` 错误响应，保留请求方法和资源路径提示。
- 修复网关使用 `lb://` 内省地址时的请求协议转换，保留服务发现及原始 URI 路径和查询。
- 修复网关入站与出站追踪头名称不同时可能重复生成请求 ID 的问题。路由转发复用同一请求的追踪上下文。
- 恢复 Jasypt 对 `GMENC(${cipher.payload})` 的解密支持。占位符解析失败时，异常消息与原因链不包含配置值。

### Removed

- Spring Boot 4 升级中移除 `fist-boot-apidoc` 的 Springfox 支持，API 文档扩展统一保留 SpringDoc 3 路径。
- Spring Boot 4 升级中移除未实际使用的 Spring Cloud Alibaba BOM 和 `fist-cloud-rpc-feign` 的 Sentinel starter 依赖。
- 移除 Groovy、Spock、groovy-tables 和 gmavenplus 构建链路。

## [3.13.1] - 2026-05-09

### Changed

- 将 `tile-crypto` 升级到 `1.8.2`，并调整 `fist-support-security` 的 Bouncy Castle Provider 传递依赖排除项。

## [3.13.0] - 2026-05-09

### Added

- 新增 `fist-sde` 首阶段模块，提供安全 envelope 编解码、签名输入规范化、基础加密签名扩展、Spring MVC Request Body 解密验签、Response Body 加密签名，以及 Spring Boot 3 自动配置入口。
- 新增 `fist-sde` secure envelope 跨语言协议规范文档，说明字段语义、payload 编码、签名输入、请求/响应示例和排查建议。
- 新增 `fist-sde` 首阶段 artifact 的 BOM 版本管理条目。
- 新增 `fist-sde-extra` 国密 SM4-GCM 加解密和 HMAC-SM3 签名实现。
- 新增 `fist-sde` 模块接入说明，覆盖服务端启用、默认算法、国密 Provider、必需 Bean、异常转换和首阶段边界。
- 新增 `fist-sde-extra` SM3 摘要适配实现。

### Changed

- 将 Bouncy Castle Provider 依赖从 `bcprov-jdk15to18` 切换为 `bcprov-jdk18on`，并排除 `tile-crypto` 传递带入的旧 Provider artifact。

### Fixed

- 修正 `fist-sde-web` 入站请求未校验 envelope 协议格式版本的问题，当前实现只接受 `version` 为 `1` 的请求。
- 修正 `fist-sde-extra` 测试级内存重放校验器，使其优先使用当前交换上下文的时间窗口。

### Removed

- 移除 `fist-sde-extra` 中不可用的 SM4 占位实现，保留可用的 `Sm4GcmCryptoHandler`。
