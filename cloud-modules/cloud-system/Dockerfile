FROM eclipse-temurin:17-jre

WORKDIR /app

# 非 root 运行；logs 目录供文件日志写入
RUN useradd -r -u 1001 app && mkdir logs && chown -R app /app
USER app

COPY --chown=app target/cloud-system-*.jar app.jar

ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

EXPOSE 8200
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
