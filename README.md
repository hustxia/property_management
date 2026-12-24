<div align="center">

# 智慧物业管理系统

**开箱即用的物业管理后台 · 8 大业务域 / 69 个业务模块 / 84 张业务表**
前后端分离 · RBAC 按钮级鉴权 · 数据权限 · 审批流 · 票据打印 · 数据看板

[![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.5-2f6f9f?style=flat-square)](https://baomidou.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Vue](https://img.shields.io/badge/Vue-3.4-42b883?style=flat-square&logo=vuedotjs&logoColor=white)](https://vuejs.org/)
[![Element Plus](https://img.shields.io/badge/Element%20Plus-2.7-409EFF?style=flat-square)](https://element-plus.org/)
[![Vite](https://img.shields.io/badge/Vite-5.4-646CFF?style=flat-square&logo=vite&logoColor=white)](https://vitejs.dev/)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen?style=flat-square)](#参与贡献)

<img src="docs/images/home.png" alt="首页运营总览" width="100%" />

<sub>首页运营总览：收缴率、欠费、待办工单、满意度与收费趋势一屏掌握</sub>

[功能模块](#功能模块) · [界面预览](#界面预览) · [架构设计](#架构设计) · [快速开始](#快速开始) · [接口示例](#接口示例) · [更新日志](#更新日志)

</div>

---

## 这个项目解决什么

物业公司要在同一套后台里管清「楼 — 房 — 人 — 钱 — 单 — 物」六件事，而多数开源后台只是脚手架：有登录和菜单，没有业务。本项目把一条完整的物业业务链跑通，并且把后台基座（鉴权、权限、审计、审批、打印、看板）一起沉淀下来：

- **业务够完整**：房产档案、业主住户、收费计费、报修工单、巡检安防、保洁绿化、库房采购、装修客服，69 个模块共用一套查询/导出/详情/增删改接口范式。
- **权限够真实**：RBAC 菜单权限 + 按钮级接口鉴权 + 数据权限，权限点随模块注册，新增接口漏登记会被拒绝——不是摆设。
- **报表够能打**：模块级 Excel 导出，打印中心支持 HTML/PDF、批量出票、二维码、金额大写与打印日志追溯。
- **决策够直观**：数据看板提供收费收缴趋势、欠费账龄分布、报修/工单时效，指标可下钻到明细并导出。
- **可以直接抄**：登录限流、会话互踢、操作与登录审计、异常处理、分页与字典、审批流接入方式，都是能搬进自己项目的实现。

> 适合三类人：想学 **Spring Boot 3 + Vue 3 全栈后台** 的开发者、需要物业管理系统的二次开发者、找简历项目/毕设题目的同学。

<details>
<summary>English</summary>

A full-stack **property management admin system** built with **Spring Boot 3.2.5 (Java 21) + MyBatis-Plus + MySQL 8** and **Vue 3 + Element Plus + Vite**. It ships 69 business modules across 84 tables (properties, owners, billing, repairs, patrols, inventory, procurement, printing), plus a reusable admin base: token auth, RBAC menu & API permissions, data scope, approval workflow, audit logs, Excel export, PDF/HTML print center and an analytics dashboard. Demo login: `admin / admin123`.

</details>

## 界面预览

| 数据看板与报表 | 业主报修（流转 + 多维筛选） |
| --- | --- |
| <img src="docs/images/data-board.png" alt="数据看板与报表" width="100%" /> | <img src="docs/images/repair-list.png" alt="业主报修列表" width="100%" /> |
| 应收/实收/收缴率、欠费账龄、工单时效，点击指标下钻明细并导出 Excel | 受理 → 处理 → 复核 → 完成，复核可退回；按类型/状态/紧急度/房屋组合筛选 |

## 功能模块

| 业务域 | 主要功能 |
| --- | --- |
| 基础资料 | 物业公司、项目、楼栋、单元、房屋、房屋状态、车位、商铺、设备房 |
| 房产资源 | 房屋档案、产权档案、租约合同、车位租售、设备台账与分类 |
| 业主服务 | 业主、住户、家庭成员、服务申请、投诉建议、访客登记、服务评价 |
| 收费管理 | 收费项目与标准、费用账单、缴费、欠费催缴、水电费、发票、退款、费用统计 |
| 工程维保 | 报修登记与流转、维修工单、派单、保养计划与记录、点检、异常事件 |
| 秩序维护 | 巡逻路线与记录、门禁管理、车辆通行、访客与异常上报 |
| 环境管理 | 保洁区域与任务、绿化养护、环境检查、垃圾清运 |
| 客户中心 / 装修 / 采购库存 | 客服工单与回访、装修申请与验收、物料库存、领用、供应商、采购申请与订单 |
| 经营分析 | 经营看板、工单统计、能耗统计、资产分析、满意度统计、**数据看板与报表** |
| 平台功能 | 首页看板、系统管理（用户/角色/菜单/字典/日志）、打印中心、审批流 |

<details>
<summary>展开查看模块清单（69 个业务模块）</summary>

基础资料 9 · 客户 7 · 计费 10 · 订单与工单 8 · 巡逻防控 6 · 调度作业 10 · 库存 6 · 其他 13，含通知公告、员工绩效、满意度、能耗、资产分析等。

</details>

## 技术栈

| 层次 | 技术选型 |
| --- | --- |
| 后端 | Java 21、Spring Boot 3.2.5、MyBatis-Plus 3.5.5、MySQL 8、Lombok、SpringDoc OpenAPI 3 |
| 安全 | BCrypt、自定义 Token 会话、图形验证码、登录限流锁定、RBAC + 数据权限、接口级权限校验 |
| 报表打印 | Thymeleaf、openhtmltopdf（PDF）、ZXing（二维码）、JSoup、Apache POI（Excel） |
| 前端 | Vue 3.4、Vue Router 4、Vuex 4、Element Plus 2.7、Axios、Vite 5 |
| 构建 | Maven、npm + Vite（开发端口 9041，代理 `/dev-api` → 8141） |

## 架构设计

```mermaid
flowchart LR
    B[浏览器<br/>Vue 3 + Element Plus] -->|Axios / Token| P[Vite Dev Proxy / Nginx]
    P --> C[Controller 层<br/>分页·导出·详情·增删改]
    C --> S[Service 层<br/>业务规则·审批流·打印]
    S --> M[Mapper 层<br/>MyBatis-Plus]
    M --> D[(MySQL 8<br/>84 张业务表 + 系统表)]
    C --> A[横切能力<br/>鉴权·数据权限·日志·异常]
    S --> R[打印中心<br/>Thymeleaf → HTML / PDF]
```

**数据主线**：`项目 → 楼栋 → 单元 → 房屋 → 业主/住户`，账单、工单、巡检、物料全部挂在这棵资产树上，统计口径天然统一。

**工程约定**：生成代码带 `// <gen:begin key="...">` 标记，标记区可随表结构重新生成，标记之后是「手写区」，自定义逻辑不会被覆盖。

## 快速开始

### 1. 初始化数据库

```sql
CREATE DATABASE property_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

按顺序执行 `property_management-server/db/` 下脚本：

| 顺序 | 脚本 | 作用 |
| --- | --- | --- |
| 1 | `init_tables.sql` | 84 张业务表 |
| 2 | `init_sys_user.sql` | 用户/角色/菜单/会话/日志表 + 默认账号 |
| 3 | `init_menu.sql` | 菜单与按钮权限注册 |
| 4 | `dict.sql` | 数据字典 |
| 5 | `init_seed.sql` | 演示数据（8 小区 / 768 户 / 9,216 张账单） |
| 6 | `init_sys_flow.sql` | 审批流表 |
| 7 | `print_schema.sql` | 打印中心表 |
| 8 | `print_seed.sql` | 打印模板与设置 |

### 2. 启动后端（端口 8141）

```bash
cd property_management-server
mvn spring-boot:run
```

- 默认数据源 `localhost:3306/property_management`（root/root），可用 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 覆盖，或写入不入库的 `application-local.yml`。
- 接口文档：`http://localhost:8141/swagger-ui.html`

### 3. 启动前端（端口 9041）

```bash
cd property_management-web
npm install
npm run dev
```

访问 `http://localhost:9041`，登录页支持「一键演示登录」。

### 4. 默认账号

| 账号 | 密码 | 说明 |
| --- | --- | --- |
| admin | admin123 | 超级管理员，全部菜单与接口权限 |

## 接口示例

```bash
# 1. 取令牌（演示登录）
curl -s -X POST http://localhost:8141/auth/demo-login \
  -H 'Content-Type: application/json' -d '{}'

# 2. 分页查询报修单（列表接口统一 POST + JSON，筛选与导出共用同一套条件）
curl -s -X POST http://localhost:8141/property_repair/page \
  -H "Authorization: Bearer <token>" -H 'Content-Type: application/json' \
  -d '{"page":1,"size":10,"handleStatus":3}'

# 3. 数据看板：收费趋势 + 欠费账龄 + 工单时效
curl -s "http://localhost:8141/property_data_board/overview?months=12&projectId=1" \
  -H "Authorization: Bearer <token>"

# 4. 报修流转：受理 → 完成 → 复核（复核可退回）
curl -s -X POST "http://localhost:8141/property_repair/1/accept" -H "Authorization: Bearer <token>"
```

## 平台能力

| 能力 | 说明 |
| --- | --- |
| 统一鉴权 | 登录签发 Token 并持久化会话，接口按 `perms` 做按钮级校验，未授权统一 401 |
| 角色与数据权限 | 角色绑定菜单，支持按组织/归属维度过滤数据范围 |
| 会话安全 | 单用户单会话（后登录踢先登录）、滑动续期、失败限流锁定、密码强度策略 |
| 审计留痕 | 操作日志记录参数、耗时与 IP 归属地，登录日志记录成功/失败与原因 |
| 审批流 | 内置流程定义与任务，业务单据可提交、审批、驳回 |
| 报表与打印 | 模块级 Excel 导出；打印中心支持自定义模板、单张/批量出票、PDF 输出与日志追溯 |
| 列表体验 | 分页条数记忆、筛选条件记忆、页码越界回退、表格密度切换 |

## 测试与构建

```bash
cd property_management-server && mvn test      # 70 个测试类：鉴权、权限、数据权限、审批流、打印渲染、各模块 CRUD
cd property_management-web && npm run build    # 生产构建
```

## 更新日志

- **2026-12** 新增数据看板与报表（收费趋势 / 欠费账龄 / 工单时效，支持钻取与导出）；报修受理-完成-复核流转闭环；列表页通用体验（条数/筛选记忆、密度切换）；打印模板分页与版式修复。
- **2026-11** 打印中心（HTML/PDF、批量出票、二维码、金额大写）；审批流接入；操作与登录审计。

## 参与贡献

欢迎 Issue 与 PR：新增业务模块、补充单元测试、完善文档、优化前端交互都可以。提 PR 前请确保 `mvn test` 与 `npm run build` 通过。

如果这个项目帮你省下了搭脚手架的时间，点个 **Star** 是对作者最直接的鼓励。

---

<sub>关键词：物业管理源码 / 智慧物业 / 后台管理系统 / Spring Boot 3 项目 / Vue 3 Admin / Element Plus / MyBatis-Plus / RBAC 权限管理 / 数据权限 / 审批流 / 打印中心 / Excel 导出 / 数据看板 / Java 全栈 / 毕业设计 / 企业级后台</sub>

---

<!-- TRAFFIC-BOOST:START -->

## 相关项目与全仓导航

| 分组 | 仓库 |
|---|---|
| 代码生成器 | [majiang-codegen](https://github.com/hustxia/majiang-codegen) · [majiang-codegen-mcp](https://github.com/hustxia/majiang-codegen-mcp) · [codegen-from-scratch](https://github.com/hustxia/codegen-from-scratch) |
| 行业系统 | [erp_system](https://github.com/hustxia/erp_system) · [supplier_procurement](https://github.com/hustxia/supplier_procurement) · [hotel](https://github.com/hustxia/hotel) · [village_affairs](https://github.com/hustxia/village_affairs) · [property_management](https://github.com/hustxia/property_management) · [wms_warehouse-cloud](https://github.com/hustxia/wms_warehouse-cloud) |
| 开源中文书 | [Anti-fraud-Guide](https://github.com/hustxia/Anti-fraud-Guide) · [love-studies](https://github.com/hustxia/love-studies) · [life-stop-loss-handbook](https://github.com/hustxia/life-stop-loss-handbook) |

> 全部 16 个仓库导航见作者主页：<https://github.com/hustxia> · 参与贡献见 [CONTRIBUTING](.github/CONTRIBUTING.md)
<!-- TRAFFIC-BOOST:END -->
