# Termux Share URL Receiver

Upgraded Android `ShareActivity` project that extracts shared HTTP/HTTPS URLs from `Intent.EXTRA_TEXT` and POSTs them directly as JSON (`{"url":"..."}`) to `http://127.0.0.1:8000/api/url_receiver` (no `com.termux.RUN_COMMAND` permission required).

## Files updated
- `app/src/main/AndroidManifest.xml` — uses `INTERNET` + `usesCleartextTraffic="true"`.
- `app/src/main/java/com/axxxlabs/linkreceiver/ShareActivity.java` — background `HttpURLConnection` JSON POST.
- `install-termux.sh` — verifies `~/url_scraper/app.py` and `~/url_scraper/start.sh`.

## Switching to HTTPS (Caddy on 8443)
Update `RECEIVER_URL` in `ShareActivity.java` to `https://127.0.0.1:8443/api/url_receiver` once your local CA/certificate is trusted on Android.
