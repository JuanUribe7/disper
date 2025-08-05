FROM gradle:8.14.3-jdk21@sha256:47ba472786e0a68921ff212a1d6fcfd1c74da9ca3b1c0e7993ea541a36055567 AS build
COPY . /home/gradle/src
WORKDIR /home/gradle/src
RUN gradle clean build
USER 1000:1000

FROM eclipse-temurin:21-jre-alpine@sha256:4ca7eff3ab0ef9b41f5fefa35efaeda9ed8d26e161e1192473b24b3a6c348aef
VOLUME /tmp
COPY --from=build /home/gradle/src/applications/app-service/build/libs/*.jar app.jar
ENV JAVA_OPTS=" -XX:+UseContainerSupport -XX:MaxRAMPercentage=70 -Djava.security.egd=file:/dev/./urandom"
# Replace with a non-root user to avoid running the container with excessive privileges
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=30s --retries=3 CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1
ENTRYPOINT [ "sh", "-c", "java $JAVA_OPTS -jar app.jar" ]