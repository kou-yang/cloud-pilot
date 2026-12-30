FROM eclipse-temurin:17-jre

WORKDIR /app

# 非 root 运行；创建应用日志目录和 Nacos 客户端日志目录
RUN useradd -r -u 1001 app && mkdir -p /app/logs /home/app/logs/nacos && chown -R app:app /app /home/app
USER app

COPY --chown=app target/cloud-system-*.jar app.jar

ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

EXPOSE 8200
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
