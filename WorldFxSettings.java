package dev.worldfx.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** All persistent settings are stored in one file under .minecraft/config. */
public final class WorldFxSettings {
    private WorldFxSettings() {}

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("worldfx.properties");

    public static boolean worldEnabled = false;
    public static String worldMode = "Classic";
    public static String colorSource = "Theme";
    public static boolean themeSync = true; // mirrors the original Theme/Custom linked setting
    public static int colorRed = 90;
    public static int colorGreen = 190;
    public static int colorBlue = 255;
    public static String starShape = "Cube";
    public static int starCount = 24;
    public static int starSpeed = 80;
    public static int starLength = 60;
    public static int starSize = 100;
    public static boolean lighting = false;
    public static double lightRadius = 4.0;
    public static int lightStrength = 100;

    public static boolean particlesEnabled = false;
    public static boolean onAttack = true;
    public static int attackCount = 20;
    public static boolean onTotem = true;
    public static int totemCount = 75;
    public static boolean projectileTrails = true;
    public static int trailCount = 3;
    public static boolean worldParticles = true;
    public static int worldCount = 10;
    public static boolean onMovement = true;
    public static String particleType = "Client";
    public static double particleSize = 0.5;
    public static boolean glow = true;
    public static double glowStrength = 0.5;
    public static boolean rotation = true;

    public static void load() {
        if (!Files.isRegularFile(FILE)) {
            save();
            return;
        }
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            p.load(reader);
            worldEnabled = bool(p, "world.enabled", worldEnabled);
            worldMode = p.getProperty("world.mode", worldMode);
            colorSource = p.getProperty("world.colorSource", colorSource);
            themeSync = "Theme".equalsIgnoreCase(colorSource);
            colorRed = integer(p, "world.red", colorRed, 0, 255);
            colorGreen = integer(p, "world.green", colorGreen, 0, 255);
            colorBlue = integer(p, "world.blue", colorBlue, 0, 255);
            starShape = p.getProperty("world.starShape", starShape);
            starCount = integer(p, "world.starCount", starCount, 4, 32);
            starSpeed = integer(p, "world.starSpeed", starSpeed, 0, 200);
            starLength = integer(p, "world.starLength", starLength, 10, 100);
            starSize = integer(p, "world.starSize", starSize, 50, 200);
            lighting = bool(p, "world.lighting", lighting);
            lightRadius = decimal(p, "world.lightRadius", lightRadius, 2, 7);
            lightStrength = integer(p, "world.lightStrength", lightStrength, 0, 150);

            particlesEnabled = bool(p, "particles.enabled", particlesEnabled);
            onAttack = bool(p, "particles.onAttack", onAttack);
            attackCount = integer(p, "particles.attackCount", attackCount, 5, 50);
            onTotem = bool(p, "particles.onTotem", onTotem);
            totemCount = integer(p, "particles.totemCount", totemCount, 20, 150);
            projectileTrails = bool(p, "particles.projectileTrails", projectileTrails);
            trailCount = integer(p, "particles.trailCount", trailCount, 1, 8);
            worldParticles = bool(p, "particles.worldParticles", worldParticles);
            worldCount = integer(p, "particles.worldCount", worldCount, 2, 60);
            onMovement = bool(p, "particles.onMovement", onMovement);
            particleType = p.getProperty("particles.type", particleType);
            particleSize = decimal(p, "particles.size", particleSize, 0, 1);
            glow = bool(p, "particles.glow", glow);
            glowStrength = decimal(p, "particles.glowStrength", glowStrength, 0, 1);
            rotation = bool(p, "particles.rotation", rotation);
        } catch (IOException ignored) {
            // Defaults stay active if the local config cannot be read.
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("world.enabled", Boolean.toString(worldEnabled));
        p.setProperty("world.mode", worldMode);
        p.setProperty("world.colorSource", colorSource);
        p.setProperty("world.themeSync", Boolean.toString("Theme".equalsIgnoreCase(colorSource)));
        p.setProperty("world.red", Integer.toString(colorRed));
        p.setProperty("world.green", Integer.toString(colorGreen));
        p.setProperty("world.blue", Integer.toString(colorBlue));
        p.setProperty("world.starShape", starShape);
        p.setProperty("world.starCount", Integer.toString(starCount));
        p.setProperty("world.starSpeed", Integer.toString(starSpeed));
        p.setProperty("world.starLength", Integer.toString(starLength));
        p.setProperty("world.starSize", Integer.toString(starSize));
        p.setProperty("world.lighting", Boolean.toString(lighting));
        p.setProperty("world.lightRadius", Double.toString(lightRadius));
        p.setProperty("world.lightStrength", Integer.toString(lightStrength));

        p.setProperty("particles.enabled", Boolean.toString(particlesEnabled));
        p.setProperty("particles.onAttack", Boolean.toString(onAttack));
        p.setProperty("particles.attackCount", Integer.toString(attackCount));
        p.setProperty("particles.onTotem", Boolean.toString(onTotem));
        p.setProperty("particles.totemCount", Integer.toString(totemCount));
        p.setProperty("particles.projectileTrails", Boolean.toString(projectileTrails));
        p.setProperty("particles.trailCount", Integer.toString(trailCount));
        p.setProperty("particles.worldParticles", Boolean.toString(worldParticles));
        p.setProperty("particles.worldCount", Integer.toString(worldCount));
        p.setProperty("particles.onMovement", Boolean.toString(onMovement));
        p.setProperty("particles.type", particleType);
        p.setProperty("particles.size", Double.toString(particleSize));
        p.setProperty("particles.glow", Boolean.toString(glow));
        p.setProperty("particles.glowStrength", Double.toString(glowStrength));
        p.setProperty("particles.rotation", Boolean.toString(rotation));

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                p.store(writer, "WorldFX local settings - no network features");
            }
        } catch (IOException ignored) {
            // The mod continues to run with in-memory settings if saving fails.
        }
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        String value = p.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    private static int integer(Properties p, String key, int fallback, int min, int max) {
        try { return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(key, Integer.toString(fallback))))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static double decimal(Properties p, String key, double fallback, double min, double max) {
        try { return Math.max(min, Math.min(max, Double.parseDouble(p.getProperty(key, Double.toString(fallback))))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    public static int color() {
        if ("Theme".equalsIgnoreCase(colorSource)) return 0xFF5ABEFF;
        return 0xFF000000 | (colorRed << 16) | (colorGreen << 8) | colorBlue;
    }
}
