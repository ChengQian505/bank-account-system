# 用最基础的Alpine系统镜像（如果这个也拉取不到，直接跳过Docker，本地运行即可）
FROM alpine:latest

# 手动安装Java8运行时（Alpine内置包管理器，不用拉取Java镜像）
RUN apk update && apk add --no-cache openjdk8-jre

# 设置时区（银行项目必备）
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 暴露端口
EXPOSE 8080

# 复制本地已打包好的jar包到容器（关键：用本地文件，不用Docker构建）
COPY target/bank-account-0.0.1-SNAPSHOT.jar /bank-account.jar

# 启动命令
ENTRYPOINT ["java", "-jar", "-Xms256m", "-Xmx256m", "/bank-account.jar"]