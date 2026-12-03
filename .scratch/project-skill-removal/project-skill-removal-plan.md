---
feature: 退役 A-Mao 项目技能与桥接
status: approved
date: 2026-12-03
---

# 退役 A-Mao 项目技能与桥接

## 本轮范围

- 作者已批准删除项目 `.agents/skills/` 中的 15 项技能和配套文件。删除前的仓库基线为 `d35253a`，可通过 `git show d35253a:.agents/skills/<name>/SKILL.md` 查阅原文。
- 作者调用 `check-commit-push`，授权补齐本轮的文档承接与初始化改造，并提交、推送工作分支。后续合并和发布按 `docs/开发规范.md` §7 单独授权。
- 通用技能由设备现有的全局配置和 Agent 分发负责。本项目继续维护自身的规范与领域文档。

## 本轮执行记录

- 2026-12-03，从 `dev` 创建本地工作分支 `chore/261203-retire-project-skills`，已删除 15 项项目技能及其 24 个 Git 跟踪文件。`git diff --check HEAD` 通过，对应 12 项全局 `SKILL.md` 的哈希与删除前一致。
- 本机实测 `.agents/setup_skills.ps1 -Check` 返回退出码 1，报告技能源目录不存在。旧桥接和文档承接仍待本方案获批后处理。删除尚未暂存或提交。
- 复核时将工作分支更名为 `chore/261203-2131-退役项目技能`。已退役初始化桥接、更新项目文档指引，清理本机旧桥接脚本。PowerShell 语法和 BOM 校验通过，默认体检及 `-Stage Skills`、`-Stage Maven`、`-Stage Skills,Maven` 均返回 0。Maven 21 个模块通过。Codex 本机技能扫描已验证全局技能可用，不再发现项目技能。
- 按作者指定的 `dev` 工作方式，将退役改动同步到 `dev` 工作区，并将项目术语入口统一为 `GLOSSARY.md`。

## 一、退役项目技能桥接

1. 在 `init.ps1` 去掉对 `.agents/setup_skills.ps1` 的调用，调整默认体检、`-Apply` 阶段列表、摘要、说明与步骤编号，保留原有 PowerShell 7 探测及 Maven、中间件和数据阶段。
2. 兼容旧命令 `-Stage Skills`。单独指定时提示桥接已退役并结束，组合指定时继续执行显式指定的其他阶段。同步更新 `docs/开发环境搭建.md` 和 `docs/开发规范.md` 的参数说明。
3. 检查本机及实际验收设备上的旧项目 junction。目前本机五个桥接目标均未发现。其他设备如有残留，只处理目标确认为本工作区 `.agents/skills/` 的旧链接，独立目录及其他目标保留。移除本项目残留的本地 `.agents/setup_skills.ps1`，清理 `.gitignore` 中项目技能目录的跟踪例外和过期说明。

## 二、把项目专属规则归回现有文档

| 原入口 | 计划承接位置与内容 |
| --- | --- |
| `project-conventions` | `AGENTS.md` 现有文档路由继续作为入口。编码、环境切换、分支和作者授权沿用当前专门文档，补齐缺失指针。 |
| `release` | `docs/开发规范.md` §5 补齐版本标记核对清单、`TODO.md` 和 `.scratch/` 清场。分支与授权继续引用 §7。 |
| `knowledge-distill` | 在 `docs/开发规范.md` §6 承接候选筛选、查重和确认步骤，引用 §5 的归档归属与现有【现象／根因／铁律】格式。 |
| `implement`、`grilling`、`grill-with-docs` | 由 `AGENTS.md` 现有工作方式及项目规范承接方案确认、小步验证、术语与 ADR 落盘规则。计划仍使用 `.agents/plan/`，归档顺序沿用 `docs/agents/issue-tracker.md`。 |
| `domain-modeling`、`tdd`、`diagnosing-bugs`、`codebase-design` | 通过 `AGENTS.md` 和 `docs/agents/domain.md` 明确项目术语入口为 `GLOSSARY.md`，ADR 沿用 `docs/adr/`。 |
| `code-review`、`to-spec`、`to-tickets` | 本地工单入口继续是 `docs/agents/issue-tracker.md`，规格与工单写入 `.scratch/`。确保相关任务先读项目入口。 |

核对 `AGENTS.md`、`TODO.md`、`docs/版本更新记录.md` 的当前入口说明，以及 `docs/adr/0004-引入dev集成分支.md` 的回退指针。历史事件记录按原样保留。逐项对照删除基线，只将当前规范缺失的项目约定补回对应文档。

## 三、验收与回退

- 检索受 Git 跟踪的文件，确认活跃脚本和文档没有引用已删除的项目技能或桥接脚本，文档中的历史记录及旧参数兼容说明可以保留。
- 检查 PowerShell 语法并实跑默认体检、单独 `-Stage Skills` 以及一个无需启动服务、导入数据的阶段选择，核对兼容提示、退出码及执行范围。核对组合参数只执行显式指定的阶段。按项目规定运行 `mvn test`。
- 用实际使用的 Agent 新会话核对通用技能可调用，并用只读任务确认 A-Mao 的术语、工单和发布入口都指向项目文档。记录实测的 Agent 和设备。
- 后续改造无法通过时，以 `d35253a` 的技能快照及改造前的 `init.ps1`、文档为回退依据。提交前核对删除、文档承接及入口退役能作为一个完整变更交付。
