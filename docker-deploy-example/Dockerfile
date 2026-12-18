# 多阶段构建：
# 1. databuilder  - 准备时区数据（Asia/Shanghai）
# 2. builder      - Maven 构建（thin jar + lib/ + config/ 目录布局）
# 3. runtime      - 仅运行时（JRE 8），复制构建产物

# ---------- 时区数据 ----------
FROM alpine:3.19 AS databuilder

RUN sed -i 's#dl-cdn.alpinelinux.org#mirrors.ustc.edu.cn#g' /etc/apk/repositories \
    && apk update \
    && apk add tzdata

RUN echo 'Asia/Shanghai' > /etc/timezone \
    && cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime

# ---------- 构建 ----------
# Maven 3.9 + JDK 8（与项目 java.version=1.8 目标一致；本地用根目录 wrapper 3.9.12 构建）
FROM maven:3.9-eclipse-temurin-8 AS builder

WORKDIR /app

# 先只拷贝 pom，利用 Docker 层缓存加速依赖下载
COPY pom.xml ./
RUN mvn -B -Dmaven.test.skip=true dependency:go-offline || true

COPY src ./src

RUN mvn -B -Dmaven.test.skip=true -Dfile.encoding=UTF-8 clean package

# ---------- 运行时 ----------
FROM amazoncorretto:8-alpine3.19-jdk
LABEL author=jianlu

ENV LANG=C.UTF-8

USER root

COPY --from=databuilder /etc/localtime /etc/localtime
COPY --from=databuilder /etc/timezone /etc/timezone

WORKDIR /usr/share/app

# 构建产物：thin jar + 依赖 lib/ + 外置配置 config/
COPY --from=builder /app/target/lib /usr/share/app/lib
COPY --from=builder /app/target/config /usr/share/app/config
COPY --from=builder /app/target/docker-deployment*.jar /usr/share/app/docker-deployment.jar
RUN mkdir -p /usr/share/app/logs

EXPOSE 8080

ENTRYPOINT ["java","-jar"]

CMD ["docker-deployment.jar"]