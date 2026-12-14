FROM eclipse-temurin:21-jre-jammy

RUN useradd --system --uid 10001 --no-create-home appuser

WORKDIR /app
COPY target/devops-demo.jar /app/app.jar

USER 10001
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
