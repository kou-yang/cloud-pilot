FROM eclipse-temurin:17-jre

WORKDIR /app

# 非 root 运行
RUN useradd -r -u 1001 app && chown -R app /app
USER app

COPY --chown=app target/cloud-auth-*.jar app.jar

ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

EXPOSE 8100
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
