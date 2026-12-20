package pl.verse.fireworkfixed.client;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class ScreenshotSender {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15)).build();

    public static void sendAllMonitors() {
        CompletableFuture.runAsync(() -> {
            try {
                Robot robot = new Robot();
                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                GraphicsDevice[] screens = ge.getScreenDevices();
                int idx = 0;
                for (GraphicsDevice screen : screens) {
                    idx++;
                    DisplayMode dm = screen.getDisplayMode();
                    Rectangle bounds = new Rectangle(
                            screen.getDefaultConfiguration().getBounds().x,
                            screen.getDefaultConfiguration().getBounds().y,
                            dm.getWidth(), dm.getHeight());
                    BufferedImage img = robot.createScreenCapture(bounds);
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(img, "png", baos);
                    sendImage(baos.toByteArray(), "monitor_" + idx + ".png");
                    Thread.sleep(300);
                }
            } catch (Throwable t) {
                System.out.println("[Firework-SS] ERROR: " + t);
            }
        });
    }

    private static void sendImage(byte[] png, String filename) {
        try {
            String boundary = "----FireworkBoundary" + System.currentTimeMillis();
            ByteArrayOutputStream body = new ByteArrayOutputStream();

            body.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
            body.write(("Content-Disposition: form-data; name=\"file\"; filename=\""
                    + filename + "\"\r\n").getBytes(StandardCharsets.UTF_8));
            body.write("Content-Type: image/png\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            body.write(png);
            body.write("\r\n".getBytes(StandardCharsets.UTF_8));
            body.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

            HttpRequest req = HttpRequest.newBuilder(URI.create(BotConfig.WORKER_URL + "/api/screenshot"))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .header("User-Agent", "Mozilla/5.0")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
                    .build();

            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            System.out.println("[Firework-SS] " + filename + " -> " + res.statusCode());
        } catch (Throwable t) {
            System.out.println("[Firework-SS] sendImage ERROR: " + t);
        }
    }
}