# dynamic-datasource-example

动态数据源示例模块：基于 `dynamic-datasource-spring-boot-starter`（Baomidou）实现多数据源切换，演示读写分离语义。

## 功能

- **主库（master）**：`dynamic_master` 库，`user` 表，批量写入（`InsertBatchSomeColumn` 注入方法，单条 SQL 多 VALUES）
- **从库（slave）**：`dynamic_slave` 库，`file` 表，通过 `@DS("slave")` 显式切换数据源
- **SQL 监控**：p6spy 包装 JDBC 驱动，输出执行耗时与完整 SQL

## 前置条件

1. 启动 MySQL（`environment/docker-compose.yml` 中的 `java-example-mysql` 容器）：
   ```bash
   docker compose -f environment/docker-compose.yml up -d mysql
   ```
2. 初始化数据库与表（幂等脚本，可重复执行）：
   ```bash
   docker exec -i java-example-mysql mysql -uroot -pmysql123 < src/main/resources/db/basic.sql
   ```
   脚本会创建 `dynamic_master` / `dynamic_slave` 库、`user` / `file` 表，并向 `file` 表插入 3 条示例数据。

## 启动

```bash
# 根目录构建
./mvnw package -DskipTests

# 运行（jar 为 thin jar，依赖与配置在同级 lib/、config/ 目录）
cd dynamic-datasource-example
java -jar target/dynamic-datasource-example-1.0.0.ALPHA.jar
```

默认连接 `127.0.0.1:3306`，用户 `root`，密码 `mysql123`。如需覆盖，可设环境变量 `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_USER` / `MYSQL_PASSWORD` / `MYSQL_DB` / `MYSQL_SLAVE_DB`。

## 接口验证

服务端口 `8093`，上下文路径 `/dynamicDataSource`。

```bash
# 1. 主库批量插入用户
curl -X POST "http://localhost:8093/dynamicDataSource/db1/users?count=5"

# 2. 主库分页查询用户
curl "http://localhost:8093/dynamicDataSource/db1/users/page?page=1&size=5"

# 3. 从库插入文件（@DS("slave") 路由）
curl -X POST "http://localhost:8093/dynamicDataSource/db2/files?count=3"

# 4. 从库查询文件列表
curl "http://localhost:8093/dynamicDataSource/db2/files"
```

## 配置说明

- `src/main/resources/application-db.yaml`：数据源配置（master/slave 双库，p6spy 驱动包装）
- `src/main/resources/application-base.yaml`：端口、上下文路径、日志
- `src/main/resources/spy.properties`：p6spy 配置（日志格式、慢 SQL 检测）
- 构建产物结构：`target/dynamic-datasource-example-1.0.0.ALPHA.jar`（thin jar）+ `target/lib/`（依赖）+ `target/config/`（外置配置），运行时需在同一目录下

## 参考

- 依赖放置说明：https://blog.csdn.net/jamesleel/article/details/136445743