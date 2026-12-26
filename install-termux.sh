#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

if [[ ! -f "$HOME/url_scraper/app.py" || ! -f "$HOME/url_scraper/start.sh" ]]; then
    echo "Missing ~/url_scraper/app.py or start.sh" >&2
    exit 1
fi

chmod +x "$HOME/url_scraper/start.sh"
echo "Ready. Start the receiver with: ~/url_scraper/start.sh"
