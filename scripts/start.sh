#!/bin/bash
set -e

echo "Starting Spring Boot"

systemctl enable library.service
systemctl restart library.service

echo "Starting Nginx"

systemctl enable nginx
systemctl restart nginx

echo "Application started"
