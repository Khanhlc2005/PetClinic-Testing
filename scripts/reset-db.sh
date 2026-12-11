#!/usr/bin/env bash
# Đặt lại MySQL; khởi động lại ứng dụng sau đó để nạp dữ liệu mẫu.
set -e
docker compose down && docker compose up -d mysql
until docker compose exec -T mysql mysqladmin ping -h 127.0.0.1 --silent; do sleep 2; done
