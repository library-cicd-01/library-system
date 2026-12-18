#!/bin/bash
set -e

echo "Stopping existing application"

if systemctl cat library.service >/dev/null 2>&1; then
    systemctl stop library.service
fi

echo "Application stopped"
