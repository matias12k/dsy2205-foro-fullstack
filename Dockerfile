FROM maven:3.9-eclipse-temurin-17 AS backend-build
WORKDIR /workspace

COPY user-service/pom.xml user-service/pom.xml
COPY forum-service/pom.xml forum-service/pom.xml
COPY moderation-service/pom.xml moderation-service/pom.xml

COPY user-service/src user-service/src
COPY forum-service/src forum-service/src
COPY moderation-service/src moderation-service/src

RUN mvn -f user-service/pom.xml clean package -DskipTests
RUN mvn -f forum-service/pom.xml clean package -DskipTests
RUN mvn -f moderation-service/pom.xml clean package -DskipTests

FROM node:20-alpine AS frontend-build
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm ci || npm install
COPY frontend/ .
RUN npm run build

FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends nginx ca-certificates \
    && rm -rf /var/lib/apt/lists/* /etc/nginx/sites-enabled/default

COPY --from=backend-build /workspace/user-service/target/*-1.0.0.jar /app/user-service.jar
COPY --from=backend-build /workspace/forum-service/target/*-1.0.0.jar /app/forum-service.jar
COPY --from=backend-build /workspace/moderation-service/target/*-1.0.0.jar /app/moderation-service.jar

COPY --from=frontend-build /app/frontend/dist/ /tmp/frontend-dist/
RUN set -e; \
    DIST_DIR=$(find /tmp/frontend-dist -name "index.html" -exec dirname {} \; | head -n 1); \
    rm -rf /usr/share/nginx/html/*; \
    cp -r "$DIST_DIR"/* /usr/share/nginx/html/; \
    rm -rf /tmp/frontend-dist

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY entrypoint.sh /entrypoint.sh
RUN sed -i 's/\r$//' /entrypoint.sh && chmod +x /entrypoint.sh

EXPOSE 80
ENTRYPOINT ["/entrypoint.sh"]