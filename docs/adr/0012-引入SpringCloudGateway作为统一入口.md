# ADR-0012：引入 Spring Cloud Gateway 作为统一入口

> 状态：已接受 | 日期：2026-12-11 | 决策人：项目作者
>
> 注：第 3 条中「下游路径保持 `/api/auth/**`、`/api/dict/**` 不变」已由 [ADR-0014](0014-网关baseURL与双api前缀修正.md) 修正为去掉下游统一 `/api` 前缀；网关路由与 `StripPrefix=2` 不变。

## 背景

- Vue 3 + Vite 前端即将开工（见 [TODO](../../TODO.md)），当前前端需分别直连 9100、9101 两个服务端口，部署后还要各自维护证书与域名。
- CORS 已在 `amao-common-web` 的 `WebConfig` 统一配置（`allowedOrigins("*")`），traceId 在 `TraceLogWebInterceptor` 统一绑定，登录校验在 `amao-common-satoken` 统一装配。这些能力代码上已不重复，但**每次调整横切策略都要重新发布所有服务**，且每个服务各自暴露入口。
- 多实例部署后，前端缺少一个稳定的南北向入口；`/api/rpc/**` 当前免鉴权（[ADR-0001](0001-rpc端点本期放行.md)），直接在服务端口上暴露。
- Spring Cloud 2025.1.0 管理的 Gateway 版本为 5.0.0，提供 `spring-cloud-starter-gateway-server-webmvc`（Servlet 栈），可与现有 MVC 技术栈保持一致。

## 决策

引入 Spring Cloud Gateway（Servlet 栈版本）作为统一南北向入口，v1 只承担路由、入口 CORS、traceId 透传三项职责；认证与授权继续留在各业务服务。

1. 新增顶层模块 `amao-gateway`，与 `amao-common`、`amao-modules` 平级，**不进 `amao-common`**。
2. 依赖 `spring-cloud-starter-gateway-server-webmvc`（Gateway 5.0.0），不引入 WebFlux。
3. 路由按路径段划分并剥离服务段：`/api/user/**` → `lb://user-service`、`/api/system/**` → `lb://system-service`，`StripPrefix=2`；下游路径保持 `/api/auth/**`、`/api/dict/**` 不变，业务代码零改动。
4. 认证仍由各服务现有的 `SaTokenConfig` 完成，网关只透传请求头；v1 不做登录态前置校验，不做权限校验。
5. 网关在入口统一处理 CORS；traceId 复用 `GlobalConst.TRACE_ID_KEY`，网关生成或透传，下游 `TraceLogWebInterceptor` 已兼容该头。
6. 开放端口 8180（可用 `SERVER_PORT` 覆盖），本地进程形态接入 `run-service.ps1`；限流、灰度等入口策略 v1 不做。
7. `/api/rpc/**` 不进入网关路由表，内部 RPC 继续按服务名直连。

## 理由

- **为什么不进 `amao-common`**：common 下的子模块都是无启动类的库，靠自动配置被业务服务引入；网关是有 main 类、有端口、有独立部署生命周期的进程。依赖方向应为 `amao-gateway → amao-common`，放反会扩大所有服务的依赖面，也不满足 common"同一能力出现第二个调用方"的下沉标准。
- **为什么用 Servlet 栈**：现有 `adapter.web`、Sa-Token、MyBatis-Plus 全部是 Servlet MVC；选 WebFlux 版网关会让项目同时维护两套技术栈，排障和人员成本都会分裂。
- **为什么用路径段**：前端只记一个 baseURL `/api`，服务归属在 URL 上显式可见，新增服务只需加一条路由，不动业务代码。被否方案：独立子域/端口——前端维护多 baseURL、证书数量翻倍；服务自改路由前缀——侵入现有契约。
- **为什么认证留在服务**：本仓库服务同构，认证已由 `amao-common-satoken` 统一装配，默认白名单也只在 `SaTokenProperties` 一处维护。网关再做登录态校验会引入第二份白名单和第二次 Redis 查询（Sa-Token 为不透明 token，网关校验等价于再查一次会话），收益仅是"未登录请求少走一跳"。业界的"认证上移网关"针对的是异构服务、无共享框架的形态。被否方案：权限校验上移网关——权限属于业务知识，会让接入层耦合各域权限模型。
- **被否方案：Nginx 纯反向代理**。可覆盖路由与 TLS，但无 Java 侧扩展能力，与脚手架定位和后续限流/灰度规划不匹配；将来仍可作为网关之前的 L4 层存在。

## 边界（锁死）

- 网关只路由显式声明的服务前缀。未登记路径一律不转发，不得配置 `/**` 通配直通。
- `/api/rpc/**` 不得出现在网关路由表内。
- v1 网关不得引入 Sa-Token 做鉴权，不得承担权限判断。
- 各服务保留现有登录校验与 `SaTokenProperties` 白名单，不得因存在网关而删除或放宽。
- 不使用 WebFlux 或 reactive 版 Gateway starter。
- 新增业务服务必须显式加入路由表并登记，禁止隐式全部转发。
- 所有服务的 `server.port` 必须支持 `${SERVER_PORT:<默认值>}` 环境覆盖；单实例调试端口保持 9100（system）/9101（user）/8180（gateway）。
- 同机多实例**不分配固定号段**：从所属服务基准端口顺延使用，需要隔离时可集中使用 `9200-9299` 临时测试带；Nacos 注册的实际端口即实例身份，用完释放。
- 多实例调试必须能辨认请求命中的实例：日志输出实例端口，调试环境可按需返回实例标识响应头。该能力与"设备/实例标识进日志"合并实现。

## 回退

前端 baseURL 改回直连 9101/9100，删除 `amao-gateway` 模块与根 pom 中的 module 声明即可。服务端无配置、无数据迁移；`/api` 前缀与各服务鉴权不受影响。
