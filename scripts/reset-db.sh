#!/usr/bin/env bash
# Reset MySQL to a clean state. Restart the app afterwards: it loads data.sql on startup.
docker compose down && docker compose up -d mysql
until docker compose exec -T mysql mysqladmin ping -h 127.0.0.1 --silent; do sleep 2; done
