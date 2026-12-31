# cloud-pilot

基于 Spring Boot 3 + Spring Cloud Alibaba 的微服务脚手架，提供 RBAC 基础能力（用户、角色、权限、日志）、JWT 双令牌认证、网关统一入口与接口文档聚合。

## 技术栈

| 依赖 | 版本 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 3.5.16 |
| Spring Cloud | 2025.0.3 |
| Spring Cloud Alibaba | 2025.0.0.0（Nacos Client 3.0.3） |
| MyBatis-Plus | 3.5.12 |
| Druid | 1.2.27 |
| Redisson | 3.50.0 |
| Knife4j / springdoc | 5.0.0 / 2.10.2 |
| java-jwt | 4.4.0 |
| Hutool | 5.8.39 |
| Micrometer Tracing / OpenTelemetry | 1.5.12 / 1.49.0（OTLP 导出到 Tempo） |

## 模块说明

```text
cloud-pilot
├── cloud-dependencies        -- 全局依赖版本管理与 Maven profile（dev/prod）
├── cloud-common              -- 公共模块（自动装配）
│   ├── cloud-common-base     -- 统一返回、异常、JWT、通用工具类（树/集合/日期/脱敏/字典等）、用户上下文接口、按环境拆分的共享默认配置 cloudpilot-common-{dev,prod}.yml
│   ├── cloud-common-web      -- 全局异常、统一响应、请求日志、traceId 响应头回写、OpenAPI、IP 工具
│   ├── cloud-common-data     -- MyBatis-Plus、Druid、分页模型、基础 Service、数据权限（@DataScope）
│   ├── cloud-common-redis    -- Redis 封装、Redisson 锁、限流、幂等
│   ├── cloud-common-security -- 登录校验拦截器、@PreAuth 权限校验、TokenService
│   ├── cloud-common-feign    -- Feign 自动配置，透传 Authorization/内部凭证（traceId 由 feign-micrometer 自动透传）
│   └── cloud-common-log      -- @SysLog 操作日志切面、异步上报（Feign 到 cloud-system）
├── cloud-api
│   └── cloud-system-api      -- 系统服务对外 DTO 与 Feign 接口
├── cloud-gateway             -- 网关服务 [9999]：路由、JWT 验签与会话校验、限流、CORS、traceId 响应头回写、Knife4j 聚合
├── cloud-auth                -- 认证服务 [8100]：登录、刷新令牌、登出、当前用户信息
├── cloud-modules
│   └── cloud-system          -- 系统服务 [8200]：用户、角色、权限、日志管理
└── sql/init.sql              -- 数据库初始化脚本（库名 cloud_pilot）
```

## 环境要求

- JDK 17+
- Maven 3.8+
- Docker 与 Docker Compose（启动 MySQL、Redis、Nacos 或整套服务）

## 快速开始

### 方式一：本地开发（基础设施用 Docker）

1. 启动 MySQL、Redis、Nacos：

```bash
docker compose up -d mysql redis nacos
```

2. 初始化数据库：首次启动 MySQL 容器会自动执行 `sql/init.sql`；如使用已有 MySQL，请手动执行该脚本。

3. 启动三个服务（IDE 直接运行或命令行）。Compose 中的 Redis 设置了开发密码 `cloudpilot`，本地启动前先设置环境变量：

```bash
mvn clean package -DskipTests
export REDIS_PASSWORD=cloudpilot
java -jar cloud-modules/cloud-system/target/cloud-system-1.0.0.jar
java -jar cloud-auth/target/cloud-auth-1.0.0.jar
java -jar cloud-gateway/target/cloud-gateway-1.0.0.jar
```

> 在 IDEA 中运行时，在对应 Run Configuration 的环境变量里加 `REDIS_PASSWORD=cloudpilot` 即可。

4. 验证登录（默认管理员 `admin` / `1`，首次登录后请修改密码）：

```bash
curl -X POST http://localhost:9999/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"account":"admin","password":"1"}'
```

接口文档：<http://localhost:9999/doc.html>（dev 环境开放，prod 环境关闭）

### 方式二：Docker Compose 一键启动（推荐）

先打包三个服务，再启动整套环境（包含 MySQL、Redis、Nacos、三个业务服务和可观测中心）：

```bash
mvn clean package -DskipTests
docker compose up -d --build
```

首次启动会自动创建 MySQL 数据库并执行 `sql/init.sql`（初始管理员 `admin` / `1`），无需手动配置 Nacos 或修改任何连接地址。

启动后访问：

- 网关接口：`http://localhost:9999`，接口文档：`http://localhost:9999/doc.html`
- Nacos 控制台：`http://localhost:8080`（Nacos 3.3.2 新版控制台；首次启动首次访问会进入管理员初始化页，用户名固定为 `nacos`，密码按页面提示自行设置，之后用该账号登录）
- 日志中心 Grafana：`http://localhost:3000`（账号 `admin` / `admin`）

> Compose 已通过环境变量把三个服务连接到容器内的 MySQL（`mysql:3306`，`root`/`root`）、Redis（`redis:6379`，密码 `cloudpilot`）和 Nacos（`nacos:8848`），本地 `application-{profile}.yml` 无需改动。Nacos 首次启动是空配置，服务会直接使用本地 `application-dev.yml` + Compose 环境变量运行；如有需要再到 Nacos 中补充配置，且配置项应保持环境变量占位符写法（如 `${MYSQL_HOST:localhost}`），避免覆盖容器内地址。
>
> 本机如已运行 MySQL（3306）、Redis（6379）或 Nacos（8848/9848/8080），请先停止，避免端口冲突。数据持久化在 Docker 命名卷中；执行 `docker compose down -v` 会清空 MySQL/Redis/Nacos 数据。

## 服务与路由

| 服务 | 端口 | 网关路径 | 说明 |
| --- | --- | --- | --- |
| cloud-gateway | 9999 | — | 统一入口、鉴权前置、跨域、文档聚合 |
| cloud-auth | 8100 | `/api/auth/**` | 认证：`/auth/login`、`/auth/refresh`、`/auth/logout`、`/auth/logoutAll`、`/auth/info` |
| cloud-system | 8200 | `/api/system/**` | 系统管理：`/system/user/**`、`/system/role/**`、`/system/permission/**` 等 |

网关会把 `/api/auth/**` 重写为 `/auth/**`、`/api/system/**` 重写为 `/system/**` 后转发到对应服务。

## 配置说明

- 配置分三层：服务公共层、环境共享层、服务环境层，环境相关的配置一律按环境隔离，改 dev 不会影响 prod。
- 服务公共层（各服务 `application.yml`）：Nacos 引导配置（`spring.application.name`、`spring.profiles.active`、`spring.cloud.nacos.*`）+ 与环境无关的服务级配置（端口与优雅停机、网关路由与 CORS、`cloud-system` 的 MyBatis-Plus、`cloud-auth` 登录失败保护）。
- 环境共享层（`cloud-common-base` 下的 `cloudpilot-common-dev.yml` / `cloudpilot-common-prod.yml`）：该环境内所有服务共用的默认配置（Redis、JWT、内部调用凭证、管理端点与 OTLP、链路采样、Feign 默认超时），dev/prod 各一份，默认值均可用环境变量覆盖；其中 Feign 默认连接超时 2s、读取超时 5s（`spring.cloud.openfeign.client.config.default.connect-timeout: 2000` / `read-timeout: 5000`，单位毫秒），个别慢接口可按客户端名单独覆盖。
- 服务环境层（各服务 `application-{dev,prod}.yml`）：该服务在该环境的配置（数据源、接口文档与 Knife4j 开关、免登录路径、控制台 ANSI 颜色等），并通过 `spring.config.import` 按顺序引入：本环境共享默认配置 → Nacos `application-{profile}.yml` → Nacos `{服务名}-{profile}.yml`。
- 配置优先级：本地 `application.yml` < 本地 `cloudpilot-common-{profile}.yml` < 本地 `application-{profile}.yml` < Nacos `application-{profile}.yml` < Nacos `{服务名}-{profile}.yml`；Nacos 中不存在的配置项回退到本地。
- 自定义配置统一使用 `cloudpilot` 前缀：`cloudpilot.security.*`（JWT、免登录路径、登录失败保护）、`cloudpilot.internal.*`（服务间调用凭证）、`cloudpilot.gateway.auth.*`（网关白名单）、`cloudpilot.gateway.client-ip.*`（客户端 IP 解析与受信代理）、`cloudpilot.global-response-switch.*`（统一响应开关）；标准与第三方配置（`spring.*`、`management.*`、`mybatis-plus.*`、`knife4j.*` 等）保持原样。
- 环境通过 Maven profile 控制：默认 `dev`，生产打包使用 `mvn clean package -Pprod`；启动时可用 `--spring.profiles.active=prod` 临时覆盖。
- `dev` 环境开放接口文档，`prod` 环境关闭接口文档与 Knife4j。

### 环境变量

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `NACOS_ADDR` | `localhost:8848` | Nacos 地址 |
| `NACOS_USERNAME` / `NACOS_PASSWORD` | `nacos` / `nacos` | Nacos 账号 |
| `MYSQL_HOST` / `MYSQL_PORT` | `localhost` / `3306` | MySQL 地址 |
| `MYSQL_DATABASE` | `cloud_pilot` | 数据库名 |
| `MYSQL_USERNAME` / `MYSQL_PASSWORD` | `root` / `root` | MySQL 账号 |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | Redis 地址 |
| `REDIS_PASSWORD` / `REDIS_DATABASE` | 空 / `0` | Redis 密码与库 |
| `JWT_SECRET` | `cloud-pilot-default-jwt-secret-please-change-in-production` | JWT 签名密钥，对应 `cloudpilot.security.jwt.secret` |
| `INTERNAL_SECRET` | `cloudpilot-internal-secret-change-me` | 服务间内部调用凭证，对应 `cloudpilot.internal.secret` |
| `OTLP_ENDPOINT` | `http://localhost:4318/v1/traces` | OpenTelemetry OTLP 上报地址，对应 `management.otlp.tracing.endpoint` |

## 配置热刷新

- 各服务本地 `application.yml` 已开启 `spring.cloud.nacos.config.refresh-enabled: true`，Nacos 中修改配置并发布后自动刷新，无需重启。
- `@ConfigurationProperties` 配置类（`cloudpilot.security.*`、`cloudpilot.internal.*`、`cloudpilot.gateway.auth.*`、`cloudpilot.global-response-switch.*` 等）在配置刷新时会自动重新绑定，直接读取最新值。
- 通过 `@Value` 注入配置的 Bean 不会自动刷新，需要在类或 `@Bean` 方法上加 `@RefreshScope`，配置变更后该 Bean 会被重建并重新注入最新值，例如：
  ```java
  @RefreshScope
  @Component
  public class SecretHolder {
      @Value("${your.secret}")
      private String secret;
  }
  ```
- 数据源、Redis、端口等启动期配置不支持热刷新，变更后重启服务即可。

## 日志与链路追踪

- **链路追踪（Micrometer Tracing + OpenTelemetry）**：各服务通过 Spring Boot 自动装配接入 Micrometer Tracing（OTel 桥接），无需手写 traceId 生成/透传代码。
  - traceId、spanId 由 Micrometer Tracing 自动写入 MDC，日志格式通过 `%X{traceId:-}`、`%X{spanId:-}` 输出，可按 spanId 定位具体某一跳的日志；控制台日志使用 `%clr` 着色（traceId 青色、spanId 品红色，dev 通过 `spring.output.ansi.enabled=always` 强制开启 ANSI，便于 IDEA 控制台区分），文件日志保持纯文本；异步线程池（如操作日志上报 `sysLogExecutor`）通过 `ContextPropagatingTaskDecorator` 传播上下文；
  - 网关与下游服务、服务间 Feign 调用统一使用 W3C `traceparent` 请求头自动透传，网关自动开启 `spring.reactor.context-propagation=auto` 保证响应式链路上下文；
  - 响应头 `X-Trace-Id` 仅用于对外回显当前链路 traceId（便于前端/排查），网关会清理外部伪造传入的 `X-Trace-Id` 等请求头；
  - 默认全采样（`management.tracing.sampling.probability: 1.0`），生产环境可按流量调低（如 `0.1`）；链路数据通过 OTLP 上报到 `OTLP_ENDPOINT`（默认 `http://localhost:4318/v1/traces`，Docker Compose 中为 `http://tempo:4318/v1/traces`）。
- **运行日志**：各服务统一通过 `cloud-common-base` 的 `logback-spring.xml` 公共片段输出控制台与按天滚动的文件日志 `logs/{服务名}.log`（保留 180 天，带 `traceId`、`spanId`），不写业务库。各服务只需保留一个引用公共片段的 `logback-spring.xml`。
- **日志与链路集中查询（Loki + Promtail + Tempo + Grafana）**：`docker compose up -d loki promtail tempo grafana` 即可启动可观测中心，Promtail 采集宿主机 `logs/*.log`（本地 IDE 运行的服务同样会被采集，容器内服务通过 `./logs:/app/logs` 挂载共用该目录），自动打上 `job=cloud-pilot`、`service={服务名}` 标签并合并异常堆栈多行日志。
  - 打开 Grafana `http://localhost:3000`（`admin` / `admin`）→ Explore → 选择 Loki 或 Tempo 数据源；
  - 查看某个服务日志：`{service="cloud-auth"}`；
  - 按一次请求的 traceId 跨服务串联日志查询（traceId 取自响应头 `X-Trace-Id`）：`{service=~".+"} |= "<traceId>"`；
  - 日志中的 `[traceId]` 会自动识别为 TraceID 链接，点击可跳转到 Tempo 查看完整调用链瀑布图；Tempo 中也可按 `service.name` 跳回 Loki 对应时间段日志；
  - 只看错误日志：`{service=~".+"} |= "ERROR"`。
  - 本地不启动 Loki/Tempo 时，也可用 `grep <traceId> logs/*.log` 快速串联各服务日志。
- **操作日志**：在 Controller 方法上标注 `@SysLog(module = "认证", operation = "登录")`，`cloud-common-log` 的切面会自动采集用户、服务名、请求方式/地址、脱敏后的请求参数、耗时、异常、`traceId`、IP，并异步上报：
  - 业务服务引入 `cloud-common-log` 依赖并配置 `@EnableFeignClients(basePackages = "com.cloudpilot.api")` 即可，默认通过 `cloud-system-api` 中的 `SystemLogApi`（Feign）上报到 `cloud-system` 的内部接口 `POST /system/log/report`（`@Inner`），无需数据源；
  - `cloud-system` 提供 `LocalSysLogReporter` 直接写入 `sys_log` 表（覆盖默认远程上报实现），并保留分页/游标查询、删除、每天 01:00 清理 7 天前日志；
  - 上报失败只记录本地 warn 日志，不影响业务请求；如需更换为 MQ 或独立日志服务，实现 `SysLogReporter` 接口即可。

## 认证与鉴权

- 登录签发 accessToken / refreshToken（JWT + Redis 会话），支持多设备会话与刷新轮换；accessToken/refreshToken 按设备维度存储在 Redis，用户信息、角色与权限按用户维度共享存储一份（多设备不重复存储），请求期间（当前用户信息、`@PreAuth`、DataScope 数据权限）均从 Redis 读取，不查库。
- 角色、权限、用户信息发生变更（分配角色/权限、角色或权限增删改、用户信息修改或删除）时，自动同步更新相关用户的 Redis 用户信息缓存（每个用户只更新一份），保留原缓存过期时间；缓存同步在数据库事务提交后执行（事务内读取快照，回滚不会污染缓存，提交后缓存刷新失败仅记录日志不影响业务结果）；用户删除或禁用时清理其全部设备令牌与用户信息缓存；内置管理员与当前登录用户不允许删除或禁用。
- 网关统一完成 JWT 验签与 Redis 会话校验（已注销/被顶掉的 token 在网关直接返回 401），通过后注入 `X-User-Id`、`X-Device-Fingerprint`、`X-Internal-Token`、`X-Client-IP`，并清理外部传入的同名请求头、`X-Trace-Id` 以及 `X-Forwarded-For`、`X-Real-IP`（traceId 由 Micrometer Tracing 生成并通过 W3C `traceparent` 透传）。
- 客户端 IP 统一由网关解析：默认只取 TCP 对端地址，忽略请求头；网关部署在 Nginx 等代理后面时，配置 `cloudpilot.gateway.client-ip.trusted-proxies`（受信代理地址正则列表，如 `10\..*`），网关会从 `X-Forwarded-For` 右侧向左取第一个非受信地址写回 `X-Client-IP`。返回前只做格式归一（IPv6 回环 `::1` → `127.0.0.1`，IPv4 映射地址 `::ffff:a.b.c.d` → `a.b.c.d`），不改变语义。网关限流、下游 `@RateLimiter(target = IP)` 与操作日志 IP 均只读 `X-Client-IP`（无该头时回退 TCP 对端地址），不再信任外部可伪造的转发头。
- 下游服务拦截器识别可信网关请求头后直接按用户标识从 Redis 加载登录信息，不再重复验签与校验会话；直连服务（无网关请求头）时回退为校验 `Authorization` 令牌。接口使用 `@PreAuth("hasPermission('user:save')")` 校验权限码。
- 服务间内部接口：在 Controller 方法（或类）上标注 `@Inner`，该接口跳过用户登录鉴权，改为校验服务间调用凭证（`X-Internal-Token` + `X-Internal-Request`，由 Feign 拦截器自动附加）；网关会剥离外部请求的这两个请求头，防止外部经网关伪造内部调用。内部接口不加载用户上下文（`UserHolder` 为空）。
- 网关路由通过 `RequestRateLimiter` + Redis 令牌桶按客户端 IP 限流（默认 10 次/秒、突发 20）；登录接口另有 `@RateLimiter` 按 IP 限流（60 秒 10 次），两处使用同一套客户端 IP 解析结果。
- 登录失败保护：同一账号在统计窗口内连续密码错误达到上限后锁定账号，锁定期间登录直接返回 `LOGIN_LOCKED_ERROR`；参数可通过 `cloudpilot.security.login-max-fail-count`（默认 5）、`cloudpilot.security.login-fail-window`（默认 15m）、`cloudpilot.security.login-lock-duration`（默认 15m）调整；登录成功或修改/重置密码后清除失败计数与锁定状态。
- Refresh Token 轮换与重用检测：每次刷新在同一设备内轮换 accessToken / refreshToken；若检测到已轮换的旧 refreshToken 被重放，立即吊销该设备的令牌（accessToken、refreshToken），不影响其他设备会话。
- 强制下线：`POST /auth/logoutAll` 退出当前用户全部设备；用户修改密码或管理员重置密码后，自动清理该用户全部设备的登录会话。

## 全局 Jackson 配置

- 日期格式统一为 `yyyy-MM-dd HH:mm:ss`（`LocalDate` 为 `yyyy-MM-dd`，`LocalTime` 为 `HH:mm:ss`），时区 `Asia/Shanghai`。
- 反序列化忽略未知字段，序列化跳过 `null` 字段，日期按字符串而非时间戳输出。

## 数据权限

- 使用 `@DataScope(tableName = "xxx", departField = "depart_id", userField = "create_by")` 指定需要控制的表及字段，支持标注在 Mapper 接口（或其方法）或 Service 方法上：Mapper 接口上的注解对该接口所有方法生效，方法上的注解优先于接口上的注解，数据权限处理器根据 `mappedStatementId` 反射读取；Service 方法上的注解由切面写入线程上下文，适用于直接使用 MyBatis-Plus 通用 CRUD 的场景；Mapper 上已标注时以 Mapper 注解为准。XML 连表查询只对 `tableName` 匹配的表追加条件。
- MyBatis-Plus 数据权限拦截器按当前用户的 `dataScope` 权限自动追加 SQL 条件（`all` / `depart_children` / `depart` / `self` / 自定义），无权限时追加 `1 = 0`。
- 业务服务实现 `DataScopeProvider` 提供权限范围、部门等数据，`cloud-system` 已提供 `CustomDataScopeProvider` 实现（从当前用户的 `dataScope` 类型权限解析）。
- 公共工具类位于 `cloud-common-base` 的 `util` 包：`TreeUtils`、`CollStreamUtils`、`SpElUtils`、`EncodeUtils`、`MaskUtils`、`LocalDateUtils`、`UUIDUtils`、`@Dict` 字典转换、`@Sensitive` 字段脱敏。
