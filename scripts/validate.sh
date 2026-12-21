#!/bin/bash
set -e

echo "Validating application"

for i in $(seq 1 20); do

    if systemctl is-active --quiet library.service &&
       systemctl is-active --quiet nginx &&
       curl -fsS --max-time 2 http://localhost/ > /dev/null &&
       curl -fsS --max-time 2 http://localhost/api/health |
           grep -q '"status"[[:space:]]*:[[:space:]]*"UP"'; then

        echo "Deployment validation successful"
        exit 0
    fi

    sleep 2
done

echo "Deployment validation failed"
journalctl -u library.service -n 50 --no-pager
exit 1