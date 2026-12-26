package com.example.shopflow.desktop;

import com.example.shopflow.ShopflowApplication;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.boot.SpringApplication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class DesktopLauncher {

    private static final int DEFAULT_PORT = 55432;

    private DesktopLauncher() {
    }

    public static void main(String[] args) throws IOException {
        Path dataDirectory = resolveDataDirectory();
        Files.createDirectories(dataDirectory);
        EmbeddedPostgres postgres = EmbeddedPostgres.builder()
                .setDataDirectory(dataDirectory)
                .setPort(resolvePort())
                .setServerConfig("listen_addresses", "127.0.0.1")
                .start();
        System.setProperty("spring.datasource.url", postgres.getJdbcUrl("postgres", "postgres"));
        System.setProperty("spring.datasource.username", "postgres");
        System.setProperty("spring.datasource.password", "postgres");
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

    private static Path resolveDataDirectory() {
        String localAppData = System.getenv("LOCALAPPDATA");
        Path base = localAppData == null || localAppData.isBlank()
                ? Paths.get(System.getProperty("user.home"), "ShopFlow")
                : Paths.get(localAppData, "ShopFlow");
        return base.resolve("data");
    }

    private static int resolvePort() {
        String configured = System.getProperty("shopflow.database.port");
        if (configured != null && !configured.isBlank()) {
            return Integer.parseInt(configured.trim());
        }
        return DEFAULT_PORT;
    }
}
