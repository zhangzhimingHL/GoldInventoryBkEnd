# Golden Inventory Backend

黄金库存管理系统后端，使用 Spring Boot、MyBatis-Plus、MySQL 和 Flyway。

## 环境要求

- JDK 17
- MySQL
- 无需全局安装 Maven，仓库提供 Maven Wrapper

当前本地验证环境为 Java 17、MySQL 9.6。Flyway 8.5.13 可以完成迁移，但会提示 MySQL 9.6 高于该版本正式测试范围。

## 创建数据库

先创建一个空数据库。可以在 DBeaver 或其他 MySQL 客户端中执行：

```sql
CREATE DATABASE gold_inventory
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;
```

首次连接空数据库并启动后端时，Flyway 会自动执行：

```text
src/main/resources/db/migration/V1__baseline.sql
```

它会创建当前项目需要的表、索引、约束和初始 Trigger，并使用 `flyway_schema_history` 记录数据库版本。随后 V2 会关闭旧 Trigger，交易规则由 Java Service 接管，避免 Java 与 Trigger 重复更新库存。

如果连接的是已有表但尚未使用 Flyway 的数据库，当前配置会将它登记为版本 1，不会重复执行 V1。

## 数据库配置

应用支持以下环境变量：

| 变量 | 是否必需 | 默认值 |
|---|---|---|
| `DB_PASSWORD` | 是 | 无 |
| `DB_USERNAME` | 否 | `root` |
| `DB_URL` | 否 | 本地 `gold_inventory` 数据库连接 |

不要把真实数据库密码写入 `application.yml` 或提交到 Git。

### IntelliJ IDEA

编辑 `GoldInventoryApplication` 的运行配置，在 `Environment variables` 中设置：

```text
DB_PASSWORD=你的本机 MySQL 密码
```

然后运行 `GoldInventoryApplication.main()`。

### PowerShell

进入后端目录后，用系统凭据窗口读取密码：

```powershell
$credential = Get-Credential -UserName root -Message "请输入 MySQL 密码"
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

应用默认监听：

```text
http://localhost:8080
```

## 验证

启动后访问：

```text
http://localhost:8080/inventory/list
```

能够返回库存 JSON，说明 Spring Boot、MySQL、MyBatis 和 Flyway 基础链路可以工作。

运行自动测试：

```powershell
$credential = Get-Credential -UserName root -Message "请输入 MySQL 密码"
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password
.\mvnw.cmd test
Remove-Item Env:DB_PASSWORD
```

自动测试使用独立的 H2 内存数据库，不会读写本机 MySQL。目前覆盖 Spring 上下文、进货成功、库存不足失败和数据库异常下的事务回滚。

## 数据库迁移规则

- 已执行的迁移文件不得直接修改。
- 数据库结构发生变化时，新建下一个版本文件，例如 `V2__add_stock_warning.sql`。
- 迁移文件按版本顺序执行，执行结果记录在 `flyway_schema_history`。
- 数据库迁移中不得包含真实业务数据、密码或本机专用账号。
