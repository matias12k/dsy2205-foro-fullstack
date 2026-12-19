#!/usr/bin/env sh
set -eu

mkdir -p /data

SPRING_DATASOURCE_URL="jdbc:h2:file:/data/users_db;DB_CLOSE_DELAY=-1;AUTO_SERVER=FALSE" \
  java -Dserver.port=8081 -jar /app/user-service.jar &
PID_USER=$!

SPRING_DATASOURCE_URL="jdbc:h2:file:/data/forum_db;DB_CLOSE_DELAY=-1;AUTO_SERVER=FALSE" \
  java -Dserver.port=8082 -jar /app/forum-service.jar &
PID_FORUM=$!

SPRING_DATASOURCE_URL="jdbc:h2:file:/data/moderation_db;DB_CLOSE_DELAY=-1;AUTO_SERVER=FALSE" \
  java -Dserver.port=8083 -jar /app/moderation-service.jar &
PID_MOD=$!

nginx -g "daemon off;" &
PID_NGINX=$!

term_handler() {
  kill -TERM "$PID_USER" "$PID_FORUM" "$PID_MOD" "$PID_NGINX" 2>/dev/null || true
  wait "$PID_USER" "$PID_FORUM" "$PID_MOD" "$PID_NGINX" 2>/dev/null || true
  exit 0
}

trap term_handler INT TERM

while kill -0 "$PID_USER" 2>/dev/null && kill -0 "$PID_FORUM" 2>/dev/null && kill -0 "$PID_MOD" 2>/dev/null && kill -0 "$PID_NGINX" 2>/dev/null; do
  sleep 2
done

term_handler