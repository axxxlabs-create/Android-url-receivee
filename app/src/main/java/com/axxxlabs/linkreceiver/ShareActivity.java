package com.axxxlabs.linkreceiver;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShareActivity extends Activity {
    // Use https://127.0.0.1:8443/api/url_receiver once your local CA/cert is trusted on Android,
    // or point at the local HTTP listener (http://127.0.0.1:8000/api/url_receiver).
    private static final String RECEIVER_URL = "http://127.0.0.1:8000/api/url_receiver";
    private static final Pattern URL_PATTERN =
            Pattern.compile("https?://[^\\s<>\"']+", Pattern.CASE_INSENSITIVE);

    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        forwardUrls();
    }

    @Override
    protected void onDestroy() {
        ioExecutor.shutdownNow();
        super.onDestroy();
    }

    private void forwardUrls() {
        CharSequence shared = getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT);
        if (shared == null) {
            Toast.makeText(this, "Share a URL to Ax Link Receiver", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Matcher matcher = URL_PATTERN.matcher(shared);
        LinkedHashSet<String> urls = new LinkedHashSet<>();
        while (matcher.find()) {
            String cleaned = trimTrailingPunctuation(matcher.group());
            if (!cleaned.isEmpty()) {
                urls.add(cleaned);
            }
        }

        if (urls.isEmpty()) {
            Toast.makeText(this, "No HTTP URL found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        final List<String> urlList = new ArrayList<>(urls);
        Toast.makeText(this, "Sending " + urlList.size() + " URL(s)...", Toast.LENGTH_SHORT).show();

        ioExecutor.execute(() -> {
            int okCount = 0;
            String lastError = null;

            for (String targetUrl : urlList) {
                try {
                    postUrl(targetUrl);
                    okCount++;
                } catch (Exception e) {
                    lastError = e.getMessage();
                }
            }

            final int success = okCount;
            final String err = lastError;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (success == urlList.size()) {
                    Toast.makeText(
                            this,
                            "Scraped & saved " + success + " URL(s)",
                            Toast.LENGTH_SHORT
                    ).show();
                } else if (success > 0) {
                    Toast.makeText(
                            this,
                            "Saved " + success + "/" + urlList.size() + " (last error: " + err + ")",
                            Toast.LENGTH_LONG
                    ).show();
                } else {
                    Toast.makeText(
                            this,
                            "Forwarding failed: " + (err != null ? err : "unknown error"),
                            Toast.LENGTH_LONG
                    ).show();
                }
                finish();
            });
        });
    }

    private void postUrl(String targetUrl) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL endpoint = new URL(RECEIVER_URL);
            conn = (HttpURLConnection) endpoint.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(20000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Accept", "application/json");

            JSONObject body = new JSONObject();
            body.put("url", targetUrl);
            byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(payload.length);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }

            int code = conn.getResponseCode();
            InputStream stream = (code >= 200 && code < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();
            String responseText = readStream(stream);

            if (code < 200 || code >= 300) {
                throw new IllegalStateException("HTTP " + code + ": " + truncate(responseText, 160));
            }

            if (!responseText.isEmpty() && responseText.trim().startsWith("[")) {
                new JSONArray(responseText);
            } else if (!responseText.isEmpty() && responseText.trim().startsWith("{")) {
                new JSONObject(responseText);
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String trimTrailingPunctuation(String raw) {
        int end = raw.length();
        while (end > 0) {
            char c = raw.charAt(end - 1);
            if (c == ')' || c == ']' || c == '}' || c == ',' || c == '.' || c == ';' || c == '!') {
                end--;
            } else {
                break;
            }
        }
        return raw.substring(0, end);
    }

    private static String readStream(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        String trimmed = s.trim();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max) + "...";
    }
}
