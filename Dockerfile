FROM eclipse-temurin:25-jdk-jammy AS build

WORKDIR /builder
ENV GRADLE_USER_HOME=/gradle

COPY build.gradle settings.gradle ./

COPY --chown=gradle:gradle . .
RUN keytool -import -trustcacerts -cacerts -noprompt -storepass changeit \
    -alias rka_ca -file cert/RKA_CA.crt && \
    ./gradlew clean build --info && \
    java -Djarmode=tools -jar build/libs/*.jar extract --layers --launcher --destination extracted

FROM gcr.io/distroless/java25:nonroot
COPY --from=build /opt/java/openjdk/lib/security/cacerts /etc/ssl/certs/java/cacerts
WORKDIR /opt/consent-to-gics
COPY --from=build /builder/extracted/dependencies/ ./
COPY --from=build /builder/extracted/spring-boot-loader/ ./
COPY --from=build /builder/extracted/snapshot-dependencies/ ./
COPY --from=build /builder/extracted/application/ ./

USER nonroot
ARG GIT_REF=""
ARG GIT_URL=""
ARG BUILD_TIME=""
ARG VERSION=0.0.0
ENV APP_VERSION=${VERSION} \
    SPRING_PROFILES_ACTIVE="prod"
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=90", "org.springframework.boot.loader.launch.JarLauncher"]

HEALTHCHECK --interval=25s --timeout=3s --retries=2 CMD ["wget" ,"--no-verbose" ,"--tries=1","http://localhost:8080/actuator/health" ,"|" ,"grep", "UP","||","exit","1"]

LABEL org.opencontainers.image.created=${BUILD_TIME} \
    org.opencontainers.image.authors="" \
    org.opencontainers.image.source=${GIT_URL} \
    org.opencontainers.image.version=${VERSION} \
    org.opencontainers.image.revision=${GIT_REF} \
    org.opencontainers.image.vendor="diz.uni-marburg.de" \
    org.opencontainers.image.title="consent-to-gics" \
    org.opencontainers.image.description="Send consent data to gICS"
