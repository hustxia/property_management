# 智慧物业管理系统（property_management）

前后端分离的物业管理后台系统。后端基于 Spring Boot 3 + MyBatis-Plus 提供统一 RESTful 接口，前端基于 Vue 3 + Element Plus 提供后台管理界面，覆盖房产档案、业主住户、收费计费、报修工单、巡检安防、库房采购、装修管理、客服满意度、经营看板与票据打印等物业全流程业务。

## 一、项目简介

系统面向物业公司、园区和商办楼宇的日常运营，以「项目 → 楼栋 → 单元 → 房屋」的资产树为数据主线，串联客户、合同、账单、工单、巡检、物料等业务对象。共 **8 大业务域、69 个业务模块、84 张业务表**，每个模块统一提供分页查询、条件导出、详情、新增/修改、删除与下拉选项接口，页面风格与交互完全一致，便于按需裁剪或扩展。

除业务功能外，工程自带一套可直接复用的后台基座：验证码登录、RBAC 角色菜单权限、按钮级接口鉴权、数据权限、会话单点互踢、登录限流、操作与登录审计日志、内置审批流、报表打印中心，以及统一的异常处理、参数校验、分页与字典支持。

## 二、功能模块

| 业务域 | 主要功能 |
| --- | --- |
| 基础资料 | 物业公司、项目、楼栋、单元、房屋、房屋状态、车位、商铺、设备房等资产档案 |
| 客户管理 | 业主、住户、家庭成员、租约合同、产权档案、客户服务请求 |
| 计费管理 | 收费项目、收费标准、费用账单、缴费、欠费催缴、水电费、发票、退款、费用统计 |
| 订单管理 | 报修登记、维修工单、投诉建议、客服工单、工单派单、回访与满意度评价 |
| 巡逻防控 | 巡逻路线、巡逻记录、门禁管理、车辆通行、访客登记、异常事件上报 |
| 调度作业 | 保洁区域与任务、绿化养护、环境检查、垃圾清运、设备台账与分类、保养计划、保养记录、点检 |
| 库存管理 | 物料分类、物料库存、物料领用、供应商、采购申请、采购订单 |
| 其他 | 通知公告、满意度统计、员工绩效、能耗统计、资产分析、经营看板 |

平台功能：

| 模块 | 说明 |
| --- | --- |
| 首页看板 | 业务概览、待办与关键指标汇总 |
| 系统管理 | 用户、角色、菜单权限、数据字典、登录日志、操作日志 |
| 打印中心 | 打印模板、票据打印、批量打印、打印设置、打印日志，支持 HTML/PDF、二维码与金额大写 |
| 审批流 | 流程定义与流程任务，支持业务单据接入审批 |

## 三、技术栈

| 层次 | 技术选型 |
| --- | --- |
| 后端 | Java 21、Spring Boot 3.2.5、MyBatis-Plus 3.5.5、MySQL 8、Lombok、SpringDoc OpenAPI 3 |
| 安全 | Spring Security Crypto（BCrypt）、自定义 Token 会话、验证码、登录限流、RBAC + 数据权限 |
| 报表打印 | Thymeleaf 模板渲染、openhtmltopdf（PDF）、ZXing（二维码）、JSoup（HTML 校验）、Apache POI（Excel 导出） |
| 前端 | Vue 3.4、Vue Router 4、Vuex 4、Element Plus 2.7、Axios、Vite 5 |
| 构建 | Maven（后端）、npm + Vite（前端） |

## 四、目录结构

```
property_management/
├── property_management-server/        后端服务（Spring Boot）
│   ├── db/                            数据库脚本
│   │   ├── init_tables.sql            业务表（84 张）
│   │   ├── init_sys_user.sql          用户/角色/菜单/会话/日志等系统表与默认账号
│   │   ├── init_menu.sql              菜单与按钮权限注册
│   │   ├── dict.sql                   数据字典
│   │   ├── init_seed.sql              业务演示数据
│   │   ├── init_sys_flow.sql          审批流表
│   │   ├── print_schema.sql           打印中心表
│   │   └── print_seed.sql             打印模板与设置初始数据
│   └── src/main/java/com/property_management/
│       ├── controller/                业务接口（分页、导出、详情、增删改、下拉选项）
│       ├── service/                   业务服务与实现
│       ├── mapper/                    MyBatis-Plus Mapper
│       ├── entity/ dto/ vo/           实体、入参、出参
│       ├── common/                    权限、数据权限、审批流、日志、分页、异常、工具
│       ├── print/                     打印中心（模板、渲染、批量、日志）
│       └── system/                    系统管理（用户、角色、菜单、字典、日志）
└── property_management-web/           前端应用（Vue 3）
    ├── src/api/                       各模块接口封装
    ├── src/views/                     业务页面、系统管理、打印中心
    ├── src/layout/                    侧边栏、面包屑、用户菜单
    ├── src/router/                    路由与登录守卫
    ├── src/utils/                     Axios 封装、打印工具
    └── vite.config.js                 开发端口 9041，代理 /dev-api → 8141
```

## 五、快速开始

### 1. 准备数据库

```sql
CREATE DATABASE property_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

按以下顺序执行 `property_management-server/db/` 下的脚本：

1. `init_tables.sql`
2. `init_sys_user.sql`
3. `init_menu.sql`
4. `dict.sql`
5. `init_seed.sql`
6. `init_sys_flow.sql`
7. `print_schema.sql`
8. `print_seed.sql`

### 2. 启动后端

```bash
cd property_management-server
mvn spring-boot:run
```

默认端口 `8141`，数据库连接默认 `localhost:3306/property_management`（root/root），可用环境变量 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 覆盖，或在 `application-local.yml` 中配置本机私有参数（该文件不入库）。接口文档：`http://localhost:8141/swagger-ui.html`。

### 3. 启动前端

```bash
cd property_management-web
npm install
npm run dev
```

访问 `http://localhost:9041`，开发环境通过 `/dev-api` 代理到后端 `8141` 端口。生产构建使用 `npm run build`。

### 4. 默认账号

| 账号 | 密码 | 说明 |
| --- | --- | --- |
| admin | admin123 | 超级管理员，拥有全部菜单与接口权限 |

## 六、平台能力

- **统一鉴权**：登录签发 Token 并持久化会话，接口按 `perms` 做按钮级校验，未授权请求统一返回 401。
- **角色与数据权限**：角色绑定菜单，支持按组织/归属维度过滤数据范围。
- **会话安全**：单用户单会话（后登录踢掉先登录）、滑动续期、登录失败限流锁定、验证码、密码强度策略。
- **审计留痕**：操作日志记录请求参数、耗时与 IP 归属地（优先离线库），登录日志记录成功/失败与原因。
- **审批流**：内置流程定义与流程任务，业务单据可提交、审批、驳回。
- **报表与打印**：模块级 Excel 导出；打印中心支持自定义模板、单张/批量出票、PDF 输出与打印日志追溯。

## 七、测试与构建

```bash
# 后端单元/集成测试
cd property_management-server
mvn test

# 前端生产构建
cd property_management-web
npm run build
```

后端包含 70 个测试类，覆盖登录鉴权、权限校验、数据权限、审批流、打印渲染与各业务模块的增删改查。
