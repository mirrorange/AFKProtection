package com.mirrorange.afkprotection;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class AFKProtectionConfig {
    public static final ModConfigSpec SERVER_SPEC;

    public static final ModConfigSpec.IntValue AUTO_AFK_SECONDS;
    public static final ModConfigSpec.IntValue COMMAND_AFK_DELAY_SECONDS;

    private AFKProtectionConfig() {
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        AUTO_AFK_SECONDS = builder
            .comment("Seconds an auto-mode player must stand still before entering AFK protection.")
            .defineInRange("autoAfkSeconds", 180, 0, Integer.MAX_VALUE / 20);

        COMMAND_AFK_DELAY_SECONDS = builder
            .comment("Seconds a player must stand still after using /afk before entering AFK protection.")
            .defineInRange("commandAfkDelaySeconds", 10, 0, Integer.MAX_VALUE / 20);

        SERVER_SPEC = builder.build();
    }

    public static int autoAfkTicks() {
        return secondsToTicks(AUTO_AFK_SECONDS.get());
    }

    public static int commandAfkDelayTicks() {
        return secondsToTicks(COMMAND_AFK_DELAY_SECONDS.get());
    }

    private static int secondsToTicks(int seconds) {
        return seconds * 20;
    }
}
