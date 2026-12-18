#!/bin/bash
set -e

echo "Validating application"

for i in $(seq 1 20); do

    if systemctl is-active --quiet library.service &&
       systemctl is-active --quiet nginx &&
       curl -fsS --max-time 2 \
           http://localhost/ > /dev/null; then

        STATUS=$(curl -s -o /dev/null \
            --max-time 2 \
            -w "%{http_code}" \
            http://127.0.0.1:8080/ || true)

        case "$STATUS" in
            2??|3??|401|403|404)
                echo "Deployment validation successful"
                exit 0
                ;;
        esac
    fi

    sleep 2
done

echo "Deployment validation failed"
journalctl -u library.service -n 50 --no-pager
exit 1
