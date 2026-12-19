package com.billioneater.data;

import com.billioneater.config.BillionEaterConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

public final class EatData {
    private static final Logger LOGGER = LoggerFactory.getLogger("billion_eater/data");
    private static final Map<UUID, PlayerStats> PLAYERS = new HashMap<>();

    private static boolean running;
    private static boolean dirty;
    private static int hudTicks;
    private static int saveTicks;

    private EatData() {
    }

    public static boolean isRunning() { return running; }

    public static void setRunning(MinecraftServer server, boolean value) {
        running = value;
        dirty = true;
        save(server);
    }

    public static void ensurePlayer(ServerPlayer player) {
        PlayerStats stats = PLAYERS.computeIfAbsent(player.getUUID(),
            ignored -> new PlayerStats(player.getGameProfile().getName()));
        stats.setPlayerName(player.getGameProfile().getName());
        dirty = true;
    }

    public static void awardBlock(ServerPlayer player) {
        if (!running) return;

        PlayerStats stats = PLAYERS.computeIfAbsent(player.getUUID(),
            ignored -> new PlayerStats(player.getGameProfile().getName()));
        stats.setPlayerName(player.getGameProfile().getName());
        stats.addBlock(BillionEaterConfig.MONEY_PER_BLOCK);
        dirty = true;

        if (stats.getBalance() >= BillionEaterConfig.VICTORY_TARGET) {
            player.serverLevel().getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("§6" + player.getGameProfile().getName() + " достиг миллиарда! Победа!"),
                false
            );
            running = false;
        }
    }

    public static void handleDeath(ServerPlayer player) {
        PlayerStats stats = PLAYERS.computeIfAbsent(player.getUUID(),
            ignored -> new PlayerStats(player.getGameProfile().getName()));
        stats.setPlayerName(player.getGameProfile().getName());
        stats.loseBalance();
        dirty = true;
        save(player.serverLevel().getServer());
    }

    public static PlayerStats getStats(UUID playerId) {
        return PLAYERS.computeIfAbsent(playerId, ignored -> new PlayerStats("Unknown"));
    }

    public static List<Map.Entry<UUID, PlayerStats>> leaderboard(int limit) {
        return PLAYERS.entrySet().stream()
            .sorted(Map.Entry.<UUID, PlayerStats>comparingByValue(
                Comparator.comparingLong(PlayerStats::getBalance).reversed()))
            .limit(Math.max(1, limit))
            .toList();
    }

    public static void tick(MinecraftServer server) {
        if (running && ++hudTicks >= 10) {
            hudTicks = 0;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                PlayerStats stats = PLAYERS.computeIfAbsent(player.getUUID(),
                    ignored -> new PlayerStats(player.getGameProfile().getName()));
                stats.setPlayerName(player.getGameProfile().getName());
                player.displayClientMessage(
                    Component.literal("§6$" + stats.getBalance() + " §8| §fБлоков съедено: §a" + stats.getBlocksEaten()),
                    true
                );
            }
        }

        if (++saveTicks >= BillionEaterConfig.AUTOSAVE_TICKS) {
            saveTicks = 0;
            if (dirty) save(server);
        }
    }

    public static void load(MinecraftServer server) {
        PLAYERS.clear();
        running = false;
        dirty = false;
        hudTicks = 0;
        saveTicks = 0;

        Path file = getDataFile(server);
        if (!Files.exists(file)) return;

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
            running = Boolean.parseBoolean(properties.getProperty("mode.running", "false"));

            for (String key : properties.stringPropertyNames()) {
                if (!key.startsWith("player.")) continue;

                String path = key.substring("player.".length());
                int separator = path.lastIndexOf('.');
                if (separator <= 0 || separator == path.length() - 1) continue;

                try {
                    UUID uuid = UUID.fromString(path.substring(0, separator));
                    String field = path.substring(separator + 1);
                    PlayerStats stats = PLAYERS.computeIfAbsent(uuid, ignored -> new PlayerStats("Unknown"));
                    String value = properties.getProperty(key);
                    switch (field) {
                        case "name" -> stats.setPlayerName(value);
                        case "balance" -> stats.setBalance(Long.parseLong(value));
                        case "blocks" -> stats.setBlocksEaten(Long.parseLong(value));
                        default -> { }
                    }
                } catch (IllegalArgumentException exception) {
                    LOGGER.warn("Skipping invalid player data key: {}", key);
                }
            }
        } catch (IOException exception) {
            LOGGER.error("Could not load saved game data from {}", file, exception);
        }
    }

    public static void save(MinecraftServer server) {
        Path file = getDataFile(server);
        Path temporaryFile = file.resolveSibling(file.getFileName() + ".tmp");
        Properties properties = new Properties();

        properties.setProperty("mode.running", Boolean.toString(running));
        for (Map.Entry<UUID, PlayerStats> entry : PLAYERS.entrySet()) {
            String prefix = "player." + entry.getKey() + ".";
            PlayerStats stats = entry.getValue();
            properties.setProperty(prefix + "name", stats.getPlayerName());
            properties.setProperty(prefix + "balance", Long.toString(stats.getBalance()));
            properties.setProperty(prefix + "blocks", Long.toString(stats.getBlocksEaten()));
        }

        try {
            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(temporaryFile)) {
                properties.store(output, "Billion Eater world data");
            }
            try {
                Files.move(temporaryFile, file,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            dirty = false;
        } catch (IOException exception) {
            LOGGER.error("Could not save game data to {}", file, exception);
        }
    }

    private static Path getDataFile(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("data").resolve("billion_eater.properties");
    }
}
