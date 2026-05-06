#!/usr/bin/env bash
set -euo pipefail

export TZ=${TZ:-Asia/Shanghai}

log() {
  printf '[reservation-system] %s\n' "$1"
}

stop_services() {
  log "Stopping services..."
  nginx -s quit >/dev/null 2>&1 || true
  mysqladmin -uroot -proot shutdown >/dev/null 2>&1 || true
}

trap stop_services EXIT

log "Starting MySQL on 127.0.0.1:3306"
mkdir -p /var/run/mysqld
chown -R mysql:mysql /var/run/mysqld /var/lib/mysql

if [ ! -d /var/lib/mysql/mysql ]; then
  mysqld --initialize-insecure --user=mysql --datadir=/var/lib/mysql
fi

mysqld_safe --datadir=/var/lib/mysql --bind-address=127.0.0.1 >/var/log/mysql-start.log 2>&1 &

for _ in $(seq 1 60); do
  if mysqladmin ping -uroot -proot --silent >/dev/null 2>&1 || mysqladmin ping -uroot --silent >/dev/null 2>&1; then
    break
  fi
  sleep 2
done

if ! mysqladmin ping -uroot -proot --silent >/dev/null 2>&1 && ! mysqladmin ping -uroot --silent >/dev/null 2>&1; then
  log "MySQL failed to start"
  cat /var/log/mysql-start.log || true
  exit 1
fi

mysql -uroot -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root';" >/dev/null 2>&1 || true
mysql -uroot -proot < /app/init/init.sql
log "MySQL ready, reservation_db initialized"

log "Starting Spring Boot backend on 0.0.0.0:8080"
java -jar /app/app.jar &
APP_PID=$!

for _ in $(seq 1 90); do
  if curl -fsS http://127.0.0.1:8080/api/health >/dev/null 2>&1; then
    break
  fi
  if ! kill -0 "$APP_PID" >/dev/null 2>&1; then
    log "Backend exited before becoming healthy"
    exit 1
  fi
  sleep 2
done

curl -fsS http://127.0.0.1:8080/api/health >/dev/null
log "Backend health check passed at http://localhost:8080/api/health"

log "Starting Nginx frontend on 0.0.0.0:80"
nginx
log "Frontend ready at http://localhost:80"
log "Container startup complete. Exposed ports: 80(frontend), 8080(api), 3306(mysql)"

wait "$APP_PID"
