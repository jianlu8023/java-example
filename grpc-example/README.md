# grpc-example

gRPC 示例模块：基于 `io.grpc:grpc-netty`（1.26.0）实现 gRPC 服务端与客户端，演示 proto 定义、代码生成、服务端注册与客户端调用。

## 模块结构

| 模块 | 说明 |
|------|------|
| `grpc-example-proto` | proto 定义与生成代码（`src/main/resources/proto/` 下 4 个 proto，protoc 生成的 Java 代码输出到 `src/main/java/`） |
| `grpc-example-server` | gRPC 服务端：Spring Boot 应用，内嵌 gRPC server，注册 4 个服务实现 |
| `grpc-example-client` | gRPC 客户端：Spring Boot 应用，通过 HTTP 接口触发 gRPC 调用 |

## 前置条件

无外部中间件依赖（gRPC server 内嵌于 Spring Boot 应用，端口由应用自行监听）。

## 启动

```bash
# 根目录构建（跳过测试）
./mvnw package -DskipTests

# 1. 先启动 server（web 9090 + gRPC 9092）
java -jar grpc-example/grpc-example-server/target/grpc-example-server-1.0.0.ALPHA.jar

# 2. 再启动 client（web 8080，上下文路径 /client）
java -jar grpc-example/grpc-example-client/target/grpc-example-client-1.0.0.ALPHA.jar
```

client 连接的 gRPC 地址在 `grpc-example-client/src/main/resources/application.yaml` 中配置（`grpc.ip` / `grpc.port`，默认 `127.0.0.1:9092`），如需指向其他机器请修改后重新打包，或通过启动参数覆盖：

```bash
java -jar grpc-example/grpc-example-client/target/grpc-example-client-1.0.0.ALPHA.jar --grpc.ip=192.168.1.100 --grpc.port=9092
```

## 接口验证

```bash
# ping 接口：client 收到请求后通过 gRPC 调用 server 的 PingService，返回空字符串
curl -w "\nHTTP %{http_code}\n" http://127.0.0.1:8080/client/grpc/ping
```

预期返回 `HTTP 200`，同时 server 端日志打印收到的请求（`id`、`message`、`ipaddr`）。

## 配置说明

- `grpc-example-server/src/main/resources/application.yaml`：server web 端口 `9090`、gRPC 端口 `9092`（`GrpcServerManager` 中 `@Value("${grpc.port:9092}")` 默认值与之一致）
- `grpc-example-client/src/main/resources/application.yaml`：client web 端口 `8080`、上下文路径 `/client`、gRPC 目标地址
- `grpc-example/pom.xml`：`dependencyManagement` 导入 `netty-bom 4.1.43.Final` —— grpc-java 1.26.0 与 netty 4.1.101.Final（spring-boot-dependencies 2.7.18 管理的版本）不兼容（`AbstractHttp2Headers.isEmpty()` 抛 `UnsupportedOperationException`），必须锁定 4.1.43.Final

## 注意事项

- proto 生成的 `*ServiceGrpc.java` 使用 `@javax.annotation.Generated`（protoc 3.5.1 + grpc-java 1.26.0 产物），JDK 11+ 已移除该注解类，`grpc-example-proto` 显式依赖 `javax.annotation:javax.annotation-api`。
- 构建时 `protobuf-maven-plugin` 会重新生成代码到 `src/main/java/`（`clearOutputDirectory=false`，已提交入库的生成代码与重新生成结果一致）。
- 构建产物为 fat jar（spring-boot-maven-plugin repackage），单个 jar 即可运行，无需同级 `lib/`、`config/` 目录。