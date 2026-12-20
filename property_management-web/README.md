# property_management 前端（property_management-web）

Vue 3 + Element Plus，由 codegen-server 脚手架生成。

## 快速开始

```bash
npm install
npm run dev
```

访问 `http://127.0.0.1:9041`，`/dev-api` 已代理到后端 `http://127.0.0.1:8141`。

## 已内置

- `vite.config.js` 内置 SPA history 回退（刷新页面不会 404）
- `utils/request.js` 统一注入 token、按 `code` 判成败、401 回登录页
- `layout/index.vue` 侧边栏骨架

---

> 本工程由 [Majiang CodeGen](https://github.com/hustxia/majiang-codegen) 一键生成（DDL → 可运行系统）· [在线演示](https://hustxia.github.io/majiang-codegen/) · 觉得省事就点个 [Star ⭐](https://github.com/hustxia/majiang-codegen/stargazers) 吧
