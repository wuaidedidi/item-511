# 基础镜像（选择适合 Spring Boot 运行的 Java 17 JRE，并使用 Ubuntu 系 apt 安装 MySQL 与 Nginx）
FROM eclipse-temurin:17-jre-jammy AS runtime

# 设置工作目录
WORKDIR /app

# 安装项目运行所需环境
RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates \
    curl \
    git \
    mysql-server \
    nginx \
    tzdata \
    && rm -rf /var/lib/apt/lists/*

# 构建前端
FROM node:20-bookworm-slim AS frontend-build
WORKDIR /app/frontend
COPY repo/frontend/package*.json ./
RUN npm config set registry https://registry.npmmirror.com && npm ci
COPY repo/frontend/ ./
RUN npm run build

# 构建后端
FROM maven:3.9-eclipse-temurin-17 AS backend-build
WORKDIR /app/backend
COPY repo/backend/settings.xml /usr/share/maven/ref/settings.xml
COPY repo/backend/pom.xml ./
RUN mvn -s /usr/share/maven/ref/settings.xml dependency:go-offline -B
COPY repo/backend/src ./src
RUN mvn -s /usr/share/maven/ref/settings.xml package -DskipTests -B

# 运行阶段
FROM runtime
WORKDIR /app

# 把 repo 目录下的仓库文件复制到容器 /app，并放入构建产物
COPY repo/ ./
COPY --from=backend-build /app/backend/target/*.jar /app/app.jar
COPY --from=frontend-build /app/frontend/dist/ /usr/share/nginx/html/
COPY repo/frontend/nginx.conf /etc/nginx/conf.d/default.conf

RUN chmod +x /app/scripts/start-container.sh \
    && git init \
    && git config user.email "docker@example.com" \
    && git config user.name "Docker Init" \
    && git add . \
    && git commit -m "Initial repository snapshot"

EXPOSE 80 8080 3306

CMD ["/app/scripts/start-container.sh"]
