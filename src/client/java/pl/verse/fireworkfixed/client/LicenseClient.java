package pl.verse.fireworkfixed.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.NetworkInterface;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

public final class LicenseClient {
    private static final String WORKER_URL = "https://session-auth.zbyszekrozecki4.workers.dev";
    private static final Gson GSON = new Gson();

    private LicenseClient() {}

    public static String readLicense() throws Exception {
        Path p = Path.of("config", "fireworkfixed", "license.txt");
        if (!Files.exists(p)) return "";
        return Files.readString(p).trim();
    }

    public static String hwid() throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append(System.getProperty("os.name")).append('|')
                .append(System.getProperty("os.arch")).append('|')
                .append(Runtime.getRuntime().availableProcessors()).append('|');

        var ifaces = NetworkInterface.getNetworkInterfaces();
        while (ifaces.hasMoreElements()) {
            NetworkInterface ni = ifaces.nextElement();
            byte[] mac = ni.getHardwareAddress();
            if (mac != null) sb.append(HexFormat.of().formatHex(mac)).append(',');
        }
        return sha256Hex(sb.toString());
    }

    public static void send(String message) {
        new Thread(() -> {
            try {
                String license = readLicense();
                if (license.isEmpty()) return;

                String hwid = hwid();
                long ts = Instant.now().getEpochSecond();
                String nonce = UUID.randomUUID().toString();
                String payload = ts + "." + nonce + "." + hwid + "." + message;

                String sig = hmacHex(license, payload);

                JsonObject json = new JsonObject();
                json.addProperty("license", license);
                json.addProperty("hwid", hwid);
                json.addProperty("message", message);
                json.addProperty("ts", ts);
                json.addProperty("nonce", nonce);
                json.addProperty("sig", sig);

                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(WORKER_URL + "/api/notify"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(json)))
                        .build();

                HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
            } catch (Exception ignored) {
            }
        }, "FireworkFixed-License").start();
    }

    private static String hmacHex(String key, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    private static String sha256Hex(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(md.digest(s.getBytes(StandardCharsets.UTF_8)));
    }
}