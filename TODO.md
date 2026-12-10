# TODO — A-Mao 近期待办

> 维护约定：完成即删除条目（滚动清单，不留勾选历史）；Agent 在发布收尾（见 `docs/开发规范.md` §5）与对话收尾时主动核对更新。新条目须带明确下一步与所需上下文。

## 近期待办

- [ ] **端到端闭环机械化**（`docs/开发环境搭建.md` §4）——现状：按环境搭建文档验证双服务闭环。下一步：给 `run-service.ps1` 加 `-Verify`（启动后轮询 9100/9101/8180 → 经网关登录 → 带 token 查字典），需先定"三进程就绪判定"与"调试窗口异步启动"的配合方案。
- [ ] **建立 Vue 3 + Vite 前端工程**（本仓 `amao-web/`，选型见 [ADR-0013](docs/adr/0013-前端工程形态与UI选型.md)）——现状：选型已定，工程未创建。下一步：作者放行后按 ADR-0013 建骨架（Element Plus + Tailwind + Pinia，corepack 固定 pnpm、Node 24 LTS），开发期 Vite proxy 将 `/api` 指向网关 8180，登记调试与构建命令；接口类型生成依赖后端 springdoc（见下一条）。
- [ ] **前端两项后端前置改动**（公开路径去双 `/api` 见 [ADR-0014](docs/adr/0014-网关baseURL与双api前缀修正.md)；springdoc 接入）——现状：ADR-0014 已接受（去掉下游统一 `/api` 前缀，网关路由不变），代码未改；后端尚无 OpenAPI 文档。下一步：作者放行后按 ADR-0014 边界清单同批改动，并跑 `docs/开发环境搭建.md` §4 端到端验证（含「未登录访问业务接口必须被拒」）；springdoc 接入后用 `openapi-typescript` 生成前端类型。
- [ ] RBAC 管理端 CRUD / 菜单树——登录鉴权最小闭环已落地，管理端后续迭代。
- [ ] `/api/rpc/**` 内部签名——本期放行（ADR-0001），后续收紧。

## 待决策

- [ ] **菜单树是否后端化**——现状：后端没有菜单表与菜单树接口，前端按 [ADR-0013](docs/adr/0013-前端工程形态与UI选型.md) 本地维护菜单树并按权限标识过滤。下一步：若要改由后端下发，先定菜单表结构与 `t_sys_permission`（type 1 菜单 / 2 按钮 / 3 接口）的关系，再评估前端鉴权适配器的切换成本（设计上只改一个文件）。
- [ ] **Sa-Token 会话续期**——现状：登录返回 Sa-Token 会话 token，没有刷新接口，前端遇 `code=401` 直接清 token 跳登录。下一步：评估是否需要滑动续期或刷新接口；不做则保持现状，并在登录页给出明确的会话过期提示。
- [ ] **SQL 迁移机制**——`sql/DDL.sql` 是 7 处裸 `CREATE TABLE`（非幂等），结构演进只能 `docker compose down -v`（清数据）或手工执行变更 SQL；多设备下结构一致性靠人工。下一步：先决定是否引入版本化迁移脚本（涉 `sql/`、compose、`docs/开发环境搭建.md` 三处）再动手。
- [ ] **WSL2 mirrored networking 评估（备选根治）**——当前用"宿主端口走 .env + 结构/可达性判据"处理 WinNAT 保留区间问题（踩坑 通-17）：冲突时只改本机 `.env` 一行、不动仓库。若**同一设备仍反复撞区间**，再评估 `%UserProfile%\.wslconfig` 的 `networkingMode=mirrored`（可一次性消除 NAT localhost 转发这一整类问题）。前置条件：属机器全局改动、影响该机所有 WSL 项目，且"是否真能绕过保留区间"**必须实测**（改配置 → `wsl --shutdown` → 起容器 → 看 Windows 侧监听 + 应用实测连通），按项目惯例先落 ADR 再动。

## 遗留观察（延续观察，不影响正常流程）

- [ ] Spring Cloud Alibaba 2025.1.0.0 与 Spring Boot 4.0.8 的兼容性观察。当前 Feign 按服务名经 Nacos 发现，注册或发现异常时核对依赖版本组合。
- [ ] MetaObjectHandler 审计字段自动填充（create_by/creator_name/update_by/updater_name）仍注释未实现——写库路径需手工填或后续补齐；种子 SQL 已手工填。
- [ ] Linux 调试入口对等——Linux 按 `docs/开发环境搭建.md` §3.4 使用 Maven 两段式启动，Windows 通过 `run-service.ps1` 调试。

## 等外部输入

- [ ] 无。
