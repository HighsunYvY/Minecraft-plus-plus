package dev.mcplusplus.copper;

import java.util.function.DoubleSupplier;

/** Fixed-point progress lets existing saves survive rate changes. */
public final class CopperRules {
    public static final int STEP = 600, MAX = STEP * 3;
    private CopperRules() {}

    public static int stage(int progress) {
        return Math.clamp(progress, 0, MAX) / STEP;
    }

    public static int advance(int progress, int wax, int rain, int water) {
        return wax > 0 ? progress : Math.min(MAX, progress + Math.max(rain, water));
    }

    public static int scrape(int progress) {
        return Math.max(0, stage(progress) - 1) * STEP;
    }

    public static int wear(int damage, int percent, DoubleSupplier random) {
        if (damage <= 0 || percent == 0) return damage;
        int extra = 0;
        for (int i = 0; i < damage; i++) if (random.getAsDouble() * 100 < percent) extra++;
        return damage + extra;
    }

    public static boolean pulse(int remaining) {
        return remaining > 0 && remaining % 40 == 1;
    }
}
