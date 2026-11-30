# 第一阶段：构建
FROM maven:3.8.4-openjdk-17 AS build
WORKDIR /app
# 复制所有的 pom.xml，保证多模块依赖能下载
COPY pom.xml .
COPY eis-server/pom.xml ./eis-server/
COPY eis-pojo/pom.xml ./eis-pojo/
COPY eis-common/pom.xml ./eis-common/
# 复制所有源码
COPY . .
# 打包（跳过测试）
RUN mvn clean package -DskipTests

# 第二阶段：运行
FROM openjdk:17-jdk-slim
WORKDIR /app
# 把 eis-server 下打包好的 jar 包复制过去
COPY --from=build /app/eis-server/target/*.jar app.jar
# 启动
ENTRYPOINT ["java", "-jar", "app.jar"]