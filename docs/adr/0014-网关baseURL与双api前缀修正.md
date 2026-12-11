# ADR-0014：网关 baseURL 与双 /api 前缀修正

> 状态：已接受
> 日期：2026-12-11 | 决策人：项目作者

## 背景

- 网关路由 `Path=/api/user/**` → `lb://user-service`、`/api/system/**` → `lb://system-service`，两条都配 `StripPrefix=2`（`amao-gateway/src/main/resources/application.yaml:30-41`）。
- 下游 `amao-common-web` 给所有 `@RestController` / `@Controller` 统一加 `/api` 前缀（`amao-common/amao-common-web/src/main/java/cn/studymachine/common/web/config/WebConfig.java:23-27`）。
- 两者叠加后，公开路径变成 `/api/user/api/auth/login`、`/api/system/api/dict/listDictValues`（`docs/开发环境搭建.md:76,85,93,101,111`），与 [ADR-0012](0012-引入SpringCloudGateway作为统一入口.md)「前端只记一个 baseURL `/api`」的意图不符。
- 前端尚未开工，现在修正成本最低；一旦前端按双 `/api` 写死请求路径，再改就要动全部接口函数。

## 决策

去掉下游统一 `/api` 前缀，网关路由与 `StripPrefix=2` 不变。公开路径变为 `/api/user/auth/login`、`/api/system/dict/listDictValues`，前端只记 baseURL `/api`；下游路径不再带入口前缀，内部 RPC 路径为 `/rpc/user/getUserPerm`。

本 ADR 只记录决策，代码改动尚未执行，待作者放行后按下方边界清单同批实施。

## 理由

- **为什么去掉下游前缀**：`/api` 属于入口层（网关），不该写进每个服务内部。网关出现之前，下游的 `/api` 是唯一的入口标记；网关出现之后它只剩补偿作用——网关剥一层、服务补一层，两处配置互相抵消。去掉后公开路径与下游路径只差服务段，新增服务或路由不需要额外补偿配置。
- **为什么不在网关补前缀**：另一候选是在网关 `StripPrefix=2` 之后加 `PrefixPath=/api`，后端零改动、无鉴权回归风险，公开路径同样干净。被否的原因是它把补偿永久留在网关：每新增一条路由都要补一次，漏配是运行期 404 而非编译期可见；读代码的人要先理解「服务里为什么还有 `/api`」；内部 RPC 不经网关却一直带着无意义前缀。
- **被否方案**：让前端 baseURL 或请求路径写成双 `/api`（`/api/user/api/...`）。这会把后端历史包袱泄漏进前端契约，之后每个接口都要带这段前缀。
- **更正**：2026-12-11 提问时给出的「网关改 `StripPrefix=1`」选项是错的。`StripPrefix=1` 只剥掉 `/api`，下游收到 `/user/auth/login`，而下游仍要求 `/api/auth/login`，会 404。要在下游保留 `/api` 的前提下得到干净的公开路径，必须用 `PrefixPath=/api` 或 `RewritePath`，不能只改 `StripPrefix`。

## 边界（锁死）

改动清单（缺一不可，必须同一批完成）：

1. `amao-common/amao-common-web/src/main/java/cn/studymachine/common/web/config/WebConfig.java:23-27` 删除 `configurePathMatch` 中的 `addPathPrefix`。
2. `WebConfig.java:30-35` 链路拦截器路径由 `GlobalConst.BASE_API_PREFIX + "/**"` 改为 `"/**"`，否则 traceId 不再绑定。
3. `amao-common/amao-common-satoken/src/main/java/cn/studymachine/common/satoken/config/SaTokenConfig.java:28-33` 登录拦截路径由 `GlobalConst.BASE_API_PREFIX + "/**"` 改为 `"/**"`。**漏改即整体失去登录校验**，必须与放行白名单同一批改完，并实测未登录访问业务接口被拒。
4. `amao-common/amao-common-satoken/src/main/java/cn/studymachine/common/satoken/properties/SaTokenProperties.java:22-25` 放行白名单改为 `/auth/login`、`/rpc/**`（`amao-module-user-boot/src/main/resources/application.yaml:112` 目前是注释，无需改）。
5. `amao-modules/amao-module-user/amao-module-user-rpc-api/src/main/java/cn/studymachine/user/rpc/client/UserPermissionFeignClient.java:15,25` 去掉 `BASE_API_PREFIX`，`path = UserPermRpcPaths.BASE_PATH`。
6. `GlobalConst.BASE_API_PREFIX`（`amao-common/amao-common-core/src/main/java/cn/studymachine/common/core/constant/GlobalConst.java:16`）与 `WebConstant.BASE_API_PREFIX`（`amao-common/amao-common-web/src/main/java/cn/studymachine/common/web/constant/WebConstant.java:16`）不再参与路径拼接，已随本次清理删除：`GlobalConst` 仅保留 `TRACE_ID_KEY`，`WebConstant` 类整体移除（当时唯一成员即该常量）。
7. 文档示例与描述：`docs/开发环境搭建.md:76,85,93,101,111,116`、`docs/配置与接口参考.md:27,36,46-50`、`docs/架构设计.md:49`。
8. 既有 ADR 的路径字面量（决策意图不变，只改前缀）：`docs/adr/0001-rpc端点本期放行.md:8,12,21,23,28`、`0002-rpc改走nacos注册发现.md:23,24`、`0005-rpc客户端由服务提供方维护.md:21`、`0012-引入SpringCloudGateway作为统一入口.md:20,24,37`；同时在 ADR-0012 加一行被本 ADR 修正的指针。
9. 契约注释：`FeignUserPermissionQuery.java:19`、`GetUserPermReqDTO.java:12`、`UserPermissionRpcController.java:19`、`ListDictValuesReqDTO.java:12`。

共同边界：

- `/api/rpc/**` 不进网关路由表的现状不变（ADR-0001、ADR-0012 第 7 条）；去掉下游前缀后，内部 RPC 路径为 `/rpc/**`，仍不经网关。
- 不得把鉴权前置到网关（ADR-0012 第 4 条不变）。
- 改动后必须按 `docs/开发环境搭建.md` §4 跑端到端验证（登录 → 带 token 查字典 → 登出）；**未登录访问业务接口必须被拒**，这一条专门用于发现登录拦截路径漏改。
- 前端不得在改动完成前按双 `/api` 写死任何请求路径。

## 回退

- `git revert` 该批改动即回到双 `/api` 现状；执行中发现遗漏时，恢复 `WebConfig.configurePathMatch` 与两处拦截器路径即可。
- 若整体回退不便，可在网关两条路由补 `PrefixPath=/api` 达到同样的公开路径，后端保持不动。
