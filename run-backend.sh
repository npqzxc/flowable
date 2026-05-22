#!/bin/bash
set -e

echo "Waiting for MySQL to be ready..."
for i in $(seq 1 60); do
    if mysqladmin ping -h localhost -uroot -proot --silent 2>/dev/null; then
        echo "MySQL is ready!"
        break
    fi
    if [ "$i" -eq 60 ]; then
        echo "Timeout waiting for MySQL!"
        exit 1
    fi
    sleep 2
done

echo "Starting backend..."
cd /app/backend
exec java -Duser.timezone=Asia/Shanghai -Dfile.encoding=UTF-8 -jar target/workorder-backend-1.0.0.jar
