#!/usr/bin/env node
// 从本地后端 OpenAPI 文档生成纯类型，不引入运行时 SDK。
// 用法：TOKEN=<登录令牌> pnpm gen:api <user|system>
// 文档端点受登录保护（见 docs/配置与接口参考.md），令牌取自 /api/user/auth/login 的 tokenValue。
import { execFileSync } from 'node:child_process'
import { mkdirSync, writeFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..')
const servicePorts = { user: 9101, system: 9100 }

const service = process.argv[2]
const token = process.env.TOKEN

if (!Object.hasOwn(servicePorts, service)) {
  console.error(`用法：TOKEN=<登录令牌> pnpm gen:api <${Object.keys(servicePorts).join('|')}>`)
  process.exit(1)
}
if (!token) {
  console.error('缺少 TOKEN 环境变量：先调用 /api/user/auth/login 取 tokenValue')
  process.exit(1)
}

const response = await fetch(`http://127.0.0.1:${servicePorts[service]}/v3/api-docs`, {
  headers: { Authorization: `Bearer ${token}` },
})
if (!response.ok) {
  console.error(`拉取 OpenAPI 文档失败：HTTP ${response.status}`)
  process.exit(1)
}

const cacheDir = resolve(root, 'node_modules/.tmp')
mkdirSync(cacheDir, { recursive: true })
const schemaFile = resolve(cacheDir, `${service}-openapi.json`)
writeFileSync(schemaFile, await response.text())

execFileSync('openapi-typescript', [schemaFile, '-o', `src/api/generated/${service}.d.ts`], {
  cwd: root,
  stdio: 'inherit',
  shell: true,
})
