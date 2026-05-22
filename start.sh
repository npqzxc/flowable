#!/bin/bash
set -e

mkdir -p /var/run/mysqld
chown mysql:mysql /var/run/mysqld

if [ ! -d "/var/lib/mysql/mysql" ]; then
    echo "Initializing MariaDB data directory..."
    mysql_install_db --user=mysql --datadir=/var/lib/mysql
fi

echo "Starting MariaDB for setup..."
mysqld --user=mysql --datadir=/var/lib/mysql &
MYSQL_PID=$!

for i in $(seq 1 60); do
    if mysqladmin ping -h localhost --silent 2>/dev/null; then
        echo "MariaDB is ready."
        break
    fi
    if [ "$i" -eq 60 ]; then
        echo "Timeout waiting for MariaDB!"
        exit 1
    fi
    sleep 1
done

if mysql -uroot -e "SELECT 1;" 2>/dev/null; then
    echo "Setting root password and switching to mysql_native_password..."
    mysql -uroot -e "ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';"
    mysql -uroot -proot -e "UPDATE mysql.user SET plugin='mysql_native_password' WHERE User='root'; FLUSH PRIVILEGES;"
fi

mysql -uroot -proot -e "CREATE DATABASE IF NOT EXISTS workorder CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>/dev/null || true
mysql -uroot -proot -e "CREATE USER IF NOT EXISTS 'root'@'%' IDENTIFIED BY 'root';" 2>/dev/null || true
mysql -uroot -proot -e "GRANT ALL PRIVILEGES ON *.* TO 'root'@'%' WITH GRANT OPTION; FLUSH PRIVILEGES;" 2>/dev/null || true

echo "Shutting down MariaDB for supervised startup..."
mysqladmin -uroot -proot shutdown 2>/dev/null || mysqladmin -uroot shutdown 2>/dev/null || true
wait $MYSQL_PID 2>/dev/null || true

echo "Starting all services via supervisord..."
exec /usr/bin/supervisord -n -c /etc/supervisor/supervisord.conf
