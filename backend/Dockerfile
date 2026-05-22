FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /app
COPY settings.xml /usr/share/maven/ref/settings.xml
COPY pom.xml .
RUN mvn -s /usr/share/maven/ref/settings.xml dependency:go-offline
COPY src ./src
RUN mvn -s /usr/share/maven/ref/settings.xml package -DskipTests

FROM eclipse-temurin:8-jre
WORKDIR /app
ENV TZ=Asia/Shanghai
ENV LANG=zh_CN.UTF-8
COPY --from=build /app/target/workorder-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=Asia/Shanghai", "-Dfile.encoding=UTF-8", "-jar", "app.jar"]
