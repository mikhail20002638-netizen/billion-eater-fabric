package com.billioneater.config;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class BillionEaterConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("billion_eater/config");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("billion_eater.properties");

    public static long MONEY_PER_BLOCK = 1L;
    public static long VICTORY_TARGET = 1_000_000_000L;
    public static int AUTOSAVE_TICKS = 100;
    public static int BLOCKS_PER_TICK = 24;
    public static int MAX_MINIONS_PER_PLAYER = 10;
    public static int MAX_PIRANHAS_PER_FACTORY = 20;
    public static int MAX_ACTIVE_ENTITIES_PER_PLAYER = 24;

    public static long PRICE_CHOMPING_HEAD = 1L;
    public static long PRICE_SNAKE_HEAD = 99L;
    public static long PRICE_LUCK_HEAD = 500L;
    public static long PRICE_GOLDEN_HEAD = 2_500L;
    public static long PRICE_CLONE_HEAD = 999L;
    public static long PRICE_EATER_FACTORY = 10_000L;
    public static long PRICE_IMMORTALITY_HEAD = 50_000L;
    public static long PRICE_STORM_HEAD = 99_999L;
    public static long PRICE_TSUNAMI_HEAD = 200_000L;
    public static long PRICE_EARTH_WORM = 350_000L;
    public static long PRICE_BLACK_HOLE_HEAD = 600_000L;
    public static long PRICE_SUN_EATER = 1_000_000L;

    private BillionEaterConfig() {
    }

    public static void load() {
        Properties properties = new Properties();
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) {
                try (InputStream input = Files.newInputStream(FILE)) {
                    properties.load(input);
                }
            }

            MONEY_PER_BLOCK = readLong(properties, "economy.money-per-block", MONEY_PER_BLOCK, 0L, Long.MAX_VALUE);
            VICTORY_TARGET = readLong(properties, "economy.victory-target", VICTORY_TARGET, 1L, Long.MAX_VALUE);
            AUTOSAVE_TICKS = readInt(properties, "performance.autosave-ticks", AUTOSAVE_TICKS, 20, 72_000);
            BLOCKS_PER_TICK = readInt(properties, "performance.blocks-per-tick", BLOCKS_PER_TICK, 1, 256);
            MAX_MINIONS_PER_PLAYER = readInt(properties, "performance.max-minions-per-player", MAX_MINIONS_PER_PLAYER, 0, 100);
            MAX_PIRANHAS_PER_FACTORY = readInt(properties, "performance.max-piranhas-per-factory", MAX_PIRANHAS_PER_FACTORY, 0, 200);
            MAX_ACTIVE_ENTITIES_PER_PLAYER = readInt(properties, "performance.max-active-entities-per-player", MAX_ACTIVE_ENTITIES_PER_PLAYER, 1, 256);

            PRICE_CHOMPING_HEAD = readLong(properties, "shop.chomping-head", PRICE_CHOMPING_HEAD, 0L, Long.MAX_VALUE);
            PRICE_SNAKE_HEAD = readLong(properties, "shop.snake-head", PRICE_SNAKE_HEAD, 0L, Long.MAX_VALUE);
            PRICE_LUCK_HEAD = readLong(properties, "shop.luck-head", PRICE_LUCK_HEAD, 0L, Long.MAX_VALUE);
            PRICE_GOLDEN_HEAD = readLong(properties, "shop.golden-head", PRICE_GOLDEN_HEAD, 0L, Long.MAX_VALUE);
            PRICE_CLONE_HEAD = readLong(properties, "shop.clone-head", PRICE_CLONE_HEAD, 0L, Long.MAX_VALUE);
            PRICE_EATER_FACTORY = readLong(properties, "shop.eater-factory", PRICE_EATER_FACTORY, 0L, Long.MAX_VALUE);
            PRICE_IMMORTALITY_HEAD = readLong(properties, "shop.immortality-head", PRICE_IMMORTALITY_HEAD, 0L, Long.MAX_VALUE);
            PRICE_STORM_HEAD = readLong(properties, "shop.storm-head", PRICE_STORM_HEAD, 0L, Long.MAX_VALUE);
            PRICE_TSUNAMI_HEAD = readLong(properties, "shop.tsunami-head", PRICE_TSUNAMI_HEAD, 0L, Long.MAX_VALUE);
            PRICE_EARTH_WORM = readLong(properties, "shop.earth-worm", PRICE_EARTH_WORM, 0L, Long.MAX_VALUE);
            PRICE_BLACK_HOLE_HEAD = readLong(properties, "shop.black-hole-head", PRICE_BLACK_HOLE_HEAD, 0L, Long.MAX_VALUE);
            PRICE_SUN_EATER = readLong(properties, "shop.sun-eater", PRICE_SUN_EATER, 0L, Long.MAX_VALUE);

            writeDefaults(properties);
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "Billion Eater settings - edit values, then restart Minecraft");
            }
        } catch (IOException exception) {
            LOGGER.error("Could not load config at {}", FILE, exception);
        }
    }

    private static long readLong(Properties p, String key, long fallback, long min, long max) {
        try {
            long value = Long.parseLong(p.getProperty(key, Long.toString(fallback)).trim());
            return Math.max(min, Math.min(max, value));
        } catch (NumberFormatException exception) {
            LOGGER.warn("Invalid number for {}. Using {}", key, fallback);
            return fallback;
        }
    }

    private static int readInt(Properties p, String key, int fallback, int min, int max) {
        try {
            int value = Integer.parseInt(p.getProperty(key, Integer.toString(fallback)).trim());
            return Math.max(min, Math.min(max, value));
        } catch (NumberFormatException exception) {
            LOGGER.warn("Invalid number for {}. Using {}", key, fallback);
            return fallback;
        }
    }

    private static void writeDefaults(Properties p) {
        p.putIfAbsent("economy.money-per-block", Long.toString(MONEY_PER_BLOCK));
        p.putIfAbsent("economy.victory-target", Long.toString(VICTORY_TARGET));
        p.putIfAbsent("performance.autosave-ticks", Integer.toString(AUTOSAVE_TICKS));
        p.putIfAbsent("performance.blocks-per-tick", Integer.toString(BLOCKS_PER_TICK));
        p.putIfAbsent("performance.max-minions-per-player", Integer.toString(MAX_MINIONS_PER_PLAYER));
        p.putIfAbsent("performance.max-piranhas-per-factory", Integer.toString(MAX_PIRANHAS_PER_FACTORY));
        p.putIfAbsent("performance.max-active-entities-per-player", Integer.toString(MAX_ACTIVE_ENTITIES_PER_PLAYER));

        p.putIfAbsent("shop.chomping-head", Long.toString(PRICE_CHOMPING_HEAD));
        p.putIfAbsent("shop.snake-head", Long.toString(PRICE_SNAKE_HEAD));
        p.putIfAbsent("shop.luck-head", Long.toString(PRICE_LUCK_HEAD));
        p.putIfAbsent("shop.golden-head", Long.toString(PRICE_GOLDEN_HEAD));
        p.putIfAbsent("shop.clone-head", Long.toString(PRICE_CLONE_HEAD));
        p.putIfAbsent("shop.eater-factory", Long.toString(PRICE_EATER_FACTORY));
        p.putIfAbsent("shop.immortality-head", Long.toString(PRICE_IMMORTALITY_HEAD));
        p.putIfAbsent("shop.storm-head", Long.toString(PRICE_STORM_HEAD));
        p.putIfAbsent("shop.tsunami-head", Long.toString(PRICE_TSUNAMI_HEAD));
        p.putIfAbsent("shop.earth-worm", Long.toString(PRICE_EARTH_WORM));
        p.putIfAbsent("shop.black-hole-head", Long.toString(PRICE_BLACK_HOLE_HEAD));
        p.putIfAbsent("shop.sun-eater", Long.toString(PRICE_SUN_EATER));
    }
}
