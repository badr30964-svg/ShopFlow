package com.example.shopflow.desktop;

import com.example.shopflow.ShopflowApplication;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.boot.SpringApplication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.util.Base64;

public final class DesktopLauncher {

    private static final int DEFAULT_PORT = 55432;

    private DesktopLauncher() {
    }

    public static void main(String[] args) throws IOException {
        Path baseDirectory = resolveBaseDirectory();
        Path dataDirectory = baseDirectory.resolve("data");
        Files.createDirectories(dataDirectory);
        EmbeddedPostgres postgres = EmbeddedPostgres.builder()
                .setDataDirectory(dataDirectory)
                .setPort(resolvePort())
                .setServerConfig("listen_addresses", "127.0.0.1")
                .start();
        System.setProperty("spring.datasource.url", postgres.getJdbcUrl("postgres", "postgres"));
        System.setProperty("spring.datasource.username", "postgres");
        System.setProperty("spring.datasource.password", "postgres");
        System.setProperty("app.security.jwt.secret", loadOrCreateSecret(baseDirectory));
        System.setProperty("spring.profiles.active", "desktop");
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                postgres.close();
            } catch (IOException ignored) {
                Thread.currentThread().interrupt();
            }
        }));
        SpringApplication.run(ShopflowApplication.class, args);
    }

    private static String loadOrCreateSecret(Path baseDirectory) throws IOException {
        Path secretFile = baseDirectory.resolve("jwt.secret");
        if (Files.exists(secretFile)) {
            String existing = Files.readString(secretFile).trim();
            if (!existing.isEmpty()) {
                return existing;
            }
        }
        byte[] bytes = new byte[48];
        new SecureRandom().nextBytes(bytes);
        String secret = Base64.getEncoder().encodeToString(bytes);
        Files.writeString(secretFile, secret);
        try {
            Files.setPosixFilePermissions(secretFile, PosixFilePermissions.fromString("rw-------"));
        } catch (UnsupportedOperationException ignored) {
            secretFile.toFile().setReadable(false, false);
            secretFile.toFile().setReadable(true, true);
        }
        return secret;
    }

    private static Path resolveBaseDirectory() {
        String localAppData = System.getenv("LOCALAPPDATA");
        Path base = localAppData == null || localAppData.isBlank()
                ? Paths.get(System.getProperty("user.home"), "ShopFlow")
                : Paths.get(localAppData, "ShopFlow");
        return base;
    }

    private static int resolvePort() {
        String configured = System.getProperty("shopflow.database.port");
        if (configured != null && !configured.isBlank()) {
            return Integer.parseInt(configured.trim());
        }
        return DEFAULT_PORT;
    }
}
