package com.mirrorange.afkprotection;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class PlayerProtectionState {
    private static final double MOVEMENT_EPSILON_SQUARED = 1.0E-6;
    private static final Map<UUID, Tracker> TRACKERS = new HashMap<>();

    private PlayerProtectionState() {
    }

    public static void update(ServerPlayer player) {
        ProtectionMode mode = ProtectionData.get(player.getServer()).getMode(player.getUUID());
        Tracker tracker = TRACKERS.computeIfAbsent(player.getUUID(), ignored -> new Tracker(player));

        switch (mode) {
            case ALWAYS -> {
                tracker.cancelManualRequest();
                tracker.setActive(player, true);
            }
            case NEVER -> {
                tracker.reset(player);
                tracker.setActive(player, false);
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

    public static boolean requestManualAfk(ServerPlayer player) {
        if (getMode(player) == ProtectionMode.NEVER) {
            return false;
        }

        Tracker tracker = TRACKERS.computeIfAbsent(player.getUUID(), ignored -> new Tracker(player));
        tracker.requestManualAfk(player);
        return true;
    }

    public static void remove(UUID playerId) {
        TRACKERS.remove(playerId);
    }

    private static final class Tracker {
        private static final Tracker INACTIVE = new Tracker();

        private ResourceKey<Level> dimension;
        private Vec3 lastPosition;
        private int stillTicks;
        private int manualAfkTicks;
        private boolean manualAfkRequested;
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
                this.manualAfkRequested = false;
                this.manualAfkTicks = 0;
                this.setActive(player, false);
                return;
            }

            if (this.stillTicks < AFKProtectionConfig.autoAfkTicks()) {
                this.stillTicks++;
            }

            if (this.manualAfkRequested && this.manualAfkTicks < AFKProtectionConfig.commandAfkDelayTicks()) {
                this.manualAfkTicks++;
            }

            boolean autoActive = this.stillTicks >= AFKProtectionConfig.autoAfkTicks();
            boolean manualActive = this.manualAfkRequested
                && this.manualAfkTicks >= AFKProtectionConfig.commandAfkDelayTicks();
            this.setActive(player, autoActive || manualActive);
        }

        private void reset(ServerPlayer player) {
            this.dimension = player.level().dimension();
            this.lastPosition = player.position();
            this.stillTicks = 0;
            this.manualAfkTicks = 0;
            this.manualAfkRequested = false;
        }

        private void requestManualAfk(ServerPlayer player) {
            this.dimension = player.level().dimension();
            this.lastPosition = player.position();
            this.manualAfkTicks = 0;
            this.manualAfkRequested = true;
        }

        private void cancelManualRequest() {
            this.manualAfkTicks = 0;
            this.manualAfkRequested = false;
        }

        private void setActive(ServerPlayer player, boolean active) {
            if (this.active == active) {
                return;
            }

            this.active = active;
            player.sendSystemMessage(active
                ? Component.literal("You are now AFK.")
                : Component.literal("You are no longer AFK."));
        }
    }
}
