# A-Mao 术语表

项目术语只在此处定义。调用链见 [域机制](docs/域机制.md)，模块边界见 [架构设计](docs/架构设计.md)。新增条目时说明项目内的含义，有容易混用的名称时补充区别。

| 术语 | 项目内含义 |
|------|------------|
| 共享层 | Maven 聚合模块 `amao-common`，包含基础类型和为各服务提供共用能力的 starter。 |
| starter | 通过 `AutoConfiguration.imports` 接入 Spring Boot 自动配置的模块。`amao-common-core` 是共享基础模块。 |
| 前端 HTTP 契约 | 自家前端调用后端时依赖的请求方法、路径、参数、鉴权约定及响应格式。 |
| `*-rpc-api` | 同系统服务间 RPC 契约模块，定义双方共用的路径、请求响应模型和调用方可启用的 Feign 客户端。 |
| `*-service` | 业务实现模块，承载各类入口、业务用例、领域和基础设施。 |
| 领域模型 | 表达业务所需的状态和规则，如账号是否允许登录。 |
| 仓储端口 | 应用用例访问业务数据的接口，以业务语义定义查询或保存操作。 |
| DO（Data Object） | 数据库表映射对象，表达持久化记录的字段。 |
| `BaseDO` | DO 的共享基类，提供主键和审计字段：`id`、`create_time`、`update_time`、`create_by`、`creator_name`、`update_by`、`updater_name`、`trace_id`。 |
| `Result<T>` | `amao-common-web` 的统一响应对象，包含 `code`、`data`、`message`。 |
| 权限标识 | 授权使用的字符串，例如 `sys:dict:list`。角色标识使用当前项目的角色名。 |
| 字典键 | 字典的标识 `dictKey`，一个键关联一组字典值。 |
| `traceId` | HTTP 请求的链路追踪标识，由 Web 拦截器写入 MDC，并随响应返回。 |
| 宿主端口 | 宿主机应用连接中间件用的端口，对应 Compose 端口映射左侧。容器内端口对应右侧。 |
| 菜单树 | 前端本地维护的导航结构，按权限标识过滤后生成动态路由。后端当前没有菜单表与菜单树接口，见 [ADR-0013](docs/adr/0013-前端工程形态与UI选型.md)。 |
| 鉴权适配器 | 前端隔离后端鉴权差异的抽象层，封装登录、取用户信息与权限标识、登出；将来改由后端下发菜单时只改这一处，见 [ADR-0013](docs/adr/0013-前端工程形态与UI选型.md)。 |
| `amao-web` | 本仓前端工程目录，Vue 3 + Vite + TypeScript，独立 pnpm 构建，不纳入 Maven 生命周期，见 [ADR-0013](docs/adr/0013-前端工程形态与UI选型.md)。 |
