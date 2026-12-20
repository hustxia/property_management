# property_management 后端（property_management-server）

由 codegen-server 脚手架生成，已包含可运行的基座能力。

## 基座能力

| 能力 | 类 | 作用 |
|---|---|---|
| 统一返回体 | `common.result.Result` | `{code,msg,data}`，前端拦截器按 code 判断 |
| 全局异常 | `common.exception.GlobalExceptionHandler` | 业务异常/参数校验/兜底 |
| 分页插件 | `common.config.MybatisPlusConfig` | 缺它 `total` 恒为 0 |
| 雪花 ID | `common.config.LongIdJacksonConfig` | 19 位 Long 转字符串，防前端精度丢失 |
| 审计填充 | `common.handler.AuditMetaObjectHandler` | createBy/updateBy 取当前用户 |
| 登录上下文 | `common.context.UserContext` | ThreadLocal 存当前用户 |

## 快速开始

```bash
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
# 编辑 application-local.yml 填数据库密码
mvn -DskipTests package
java -jar target/property_management-server.jar
```

端口 `8141`，接口文档 `http://127.0.0.1:8141/swagger-ui.html`。

包名 `com.property_management`，生成物会落在 `com.property_management.entity / mapper / service / controller / dto / vo`。

---

> 本工程由 [Majiang CodeGen](https://github.com/hustxia/majiang-codegen) 一键生成（DDL → 可运行系统）· [在线演示](https://hustxia.github.io/majiang-codegen/) · 觉得省事就点个 [Star ⭐](https://github.com/hustxia/majiang-codegen/stargazers) 吧
