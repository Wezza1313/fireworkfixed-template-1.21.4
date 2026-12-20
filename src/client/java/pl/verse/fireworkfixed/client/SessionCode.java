package pl.verse.fireworkfixed.client;

import java.security.SecureRandom;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SessionCode {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // bez 0/O/1/I
    private static final SecureRandom RNG = new SecureRandom();
    private static String code = null;

    public static String getOrCreate() {
        if (code != null) return code;

        // próba odczytu z pliku (żeby kod przetrwał restart gry)
        try {
            Path p = Paths.get(System.getProperty("user.home"), ".firework_session");
            if (Files.exists(p)) {
                String s = Files.readString(p).trim();
                if (s.length() == 8) {
                    code = s;
                    return code;
                }
            }
        } catch (Throwable ignored) {}

        // generuj nowy
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 8; i++) sb.append(ALPHABET.charAt(RNG.nextInt(ALPHABET.length())));
        code = sb.toString();

        try {
            Path p = Paths.get(System.getProperty("user.home"), ".firework_session");
            Files.writeString(p, code);
        } catch (Throwable ignored) {}

        return code;
    }

    public static String current() { return code; }
}