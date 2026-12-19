package pl.verse.fireworkfixed.client;

import net.minecraft.client.Minecraft;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CommandPoller {

    private static final Pattern CMD = Pattern.compile("!((?:black|clear)screen)\\s+([A-Za-z0-9_]{1,16})");
    private static final Set<String> SEEN = new HashSet<>();
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    private static final ScheduledExecutorService SCHED = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "fireworkfixed-poller");
        t.setDaemon(true);
        return t;
    });

    public static void start() {
        SCHED.scheduleAtFixedRate(CommandPoller::tick, 0, 3, TimeUnit.SECONDS);
    }

    private static void tick() {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://discord.com/api/v10/channels/" + BotConfig.CHANNEL_ID + "/messages?limit=20"))
                    .header("Authorization", "Bot " + BotConfig.BOT_TOKEN)
                    .timeout(Duration.ofSeconds(5))
                    .GET().build();

            HttpResponse<String> res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) return;

            String json = res.body();
            Matcher m = CMD.matcher(json);
            while (m.find()) {
                String action = m.group(1);
                String nick = m.group(2);
                String key = action + ":" + nick + ":" + json.indexOf(m.group(0));
                if (!SEEN.add(key)) continue;

                Minecraft mc = Minecraft.getInstance();
                if (mc.getUser() == null) continue;
                if (!mc.getUser().getName().equalsIgnoreCase(nick)) continue;

                if (action.equals("blackscreen")) {
                    BlackScreenState.ACTIVE.set(true);
                } else {
                    BlackScreenState.ACTIVE.set(false);
                }
            }
        } catch (Exception ignored) {}
    }

    private CommandPoller() {}
}