FROM eclipse-temurin:21-jre-alpine
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app_eventoitch.jar
RUN mkdir -p /app/uploads/usuarios /app/uploads/Espacios /app/uploads/qr
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app_eventoitch.jar"]