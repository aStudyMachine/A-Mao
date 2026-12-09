# A-Mao 术语表

项目术语只在此处定义。调用链见 [域机制](docs/域机制.md)，模块边界见 [架构设计](docs/架构设计.md)。新增条目时说明项目内的含义，有容易混用的名称时补充区别。

| 术语 | 项目内含义 |
|------|------------|
| 共享层 | Maven 聚合模块 `amao-common`，包含基础类型和为各服务提供共用能力的 starter。 |
| starter | 通过 `AutoConfiguration.imports` 接入 Spring Boot 自动配置的模块。`amao-common-core` 是共享基础模块。 |
| `*-api` | 后端 Java 门面契约模块，定义业务能力及其输入输出类型。 |
| `*-web-api` | 自家前端 HTTP 契约模块，定义路由、请求响应模型和参数校验声明。 |
| `*-rpc-api` | 同系统服务间 RPC 契约模块，定义调用双方共用的路径与请求响应模型。 |
| `*-service` | 业务实现模块，承载各类入口、业务用例、领域和基础设施。 |
| `*-rpc-client` | 由服务提供方维护、供其他服务引入的 RPC 客户端模块。 |
| 领域模型 | 表达业务所需的状态和规则，如账号是否允许登录。 |
| 仓储端口 | 应用用例访问业务数据的接口，以业务语义定义查询或保存操作。 |
| `BaseModel` | 统一 Model 的主键和审计字段：`id`、`create_time`、`update_time`、`create_by`、`creator_name`、`update_by`、`updater_name`、`trace_id`。 |
| `Result<T>` | `amao-common-web` 的统一响应对象，包含 `code`、`data`、`message`。 |
| 权限标识 | 授权使用的字符串，例如 `sys:dict:list`。角色标识使用当前项目的角色名。 |
| 字典键 | 字典的标识 `dictKey`，一个键关联一组字典值。 |
| `traceId` | HTTP 请求的链路追踪标识，由 Web 拦截器写入 MDC，并随响应返回。 |
| 宿主端口 | 宿主机应用连接中间件用的端口，对应 Compose 端口映射左侧。容器内端口对应右侧。 |
