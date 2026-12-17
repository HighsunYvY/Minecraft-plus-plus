package dev.mcplusplus.copper;

import dev.mcplusplus.McPlusPlus;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Properties;

public final class CopperConfig {
    private static final Properties VALUES = load();
    public static final int RAIN = read("rain", 2, 0, 600);
    public static final int WATER = read("water", 5, 0, 600);
    public static final int TOOL = read("toolWax", 96, 1, 9999);
    public static final int ARMOR = read("armorWax", 48, 1, 9999);
    public static final boolean PVP = Boolean.parseBoolean(VALUES.getProperty("pvp", "false"));
    public static final int[] WEAR = stages("wear",15,35,60);
    public static final int[] CHANCE = stages("chance",8,16,25);
    public static final int[] SPEED = {100, read("speed1",90,1,100), read("speed2",75,1,100), read("speed3",60,1,100)};

    private static int[] stages(String key, int a, int b, int c) {
        return new int[]{0,read(key+1,a,0,100),read(key+2,b,0,100),read(key+3,c,0,100)};
    }

    private static int read(String name, int fallback, int min, int max) {
        try {
            return Math.clamp(Integer.parseInt(VALUES.getProperty(name, String.valueOf(fallback)).trim()), min, max);
        } catch (NumberFormatException invalid) {
            McPlusPlus.LOGGER.warn("Invalid value for {}. Using {}", name, fallback);
            return fallback;
        }
    }

    private static Properties load() {
        var settings = new Properties();
        var file = FabricLoader.getInstance().getConfigDir().resolve("mcplusplus-copper.properties");
        try {
            if (Files.notExists(file)) Files.writeString(file, """
                    # Per second. Each stage takes 600 points.
                    rain=2
                    water=5
                    toolWax=96
                    armorWax=48
                    pvp=false
                    # Percentages for exposed, weathered and oxidized equipment
                    wear1=15
                    wear2=35
                    wear3=60
                    speed1=90
                    speed2=75
                    speed3=60
                    chance1=8
                    chance2=16
                    chance3=25
                    """, java.nio.file.StandardOpenOption.CREATE_NEW);
            try (var input = Files.newBufferedReader(file)) { settings.load(input); }
        } catch (IOException | IllegalArgumentException error) {
            McPlusPlus.LOGGER.warn("Could not load copper settings, using defaults",error);
            settings.clear();
        }
        return settings;
    }
    private CopperConfig() {}
}
