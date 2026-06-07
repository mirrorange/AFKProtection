package com.mirrorange.afkprotection;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class PlayerProtectionState {
    private static final int AUTO_PROTECTION_TICKS = 20 * 180;
    private static final double MOVEMENT_EPSILON_SQUARED = 1.0E-6;
    private static final Map<UUID, Tracker> TRACKERS = new HashMap<>();

    private PlayerProtectionState() {
    }

    public static void update(ServerPlayer player) {
        ProtectionMode mode = ProtectionData.get(player.getServer()).getMode(player.getUUID());
        Tracker tracker = TRACKERS.computeIfAbsent(player.getUUID(), ignored -> new Tracker(player));

        switch (mode) {
            case ALWAYS -> tracker.setActive(true);
            case NEVER -> {
                tracker.reset(player);
                tracker.setActive(false);
            }
            case AUTO -> tracker.tickAuto(player);
        }
    }

    public static boolean isProtected(ServerPlayer player) {
        ProtectionMode mode = ProtectionData.get(player.getServer()).getMode(player.getUUID());
        return switch (mode) {
            case ALWAYS -> true;
            case NEVER -> false;
            case AUTO -> TRACKERS.getOrDefault(player.getUUID(), Tracker.INACTIVE).active;
        };
    }

    public static ProtectionMode getMode(ServerPlayer player) {
        return ProtectionData.get(player.getServer()).getMode(player.getUUID());
    }

    public static void remove(UUID playerId) {
        TRACKERS.remove(playerId);
    }

    private static final class Tracker {
        private static final Tracker INACTIVE = new Tracker();

        private ResourceKey<Level> dimension;
        private Vec3 lastPosition;
        private int stillTicks;
        private boolean active;

        private Tracker() {
        }

        private Tracker(ServerPlayer player) {
            this.reset(player);
        }

        private void tickAuto(ServerPlayer player) {
            ResourceKey<Level> currentDimension = player.level().dimension();
            Vec3 currentPosition = player.position();

            if (this.dimension != currentDimension || this.lastPosition == null
                    || this.lastPosition.distanceToSqr(currentPosition) > MOVEMENT_EPSILON_SQUARED) {
                this.dimension = currentDimension;
                this.lastPosition = currentPosition;
                this.stillTicks = 0;
                this.active = false;
                return;
            }

            if (this.stillTicks < AUTO_PROTECTION_TICKS) {
                this.stillTicks++;
            }

            this.active = this.stillTicks >= AUTO_PROTECTION_TICKS;
        }

        private void reset(ServerPlayer player) {
            this.dimension = player.level().dimension();
            this.lastPosition = player.position();
            this.stillTicks = 0;
        }

        private void setActive(boolean active) {
            this.active = active;
        }
    }
}
