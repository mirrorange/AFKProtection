package com.mirrorange.afkprotection;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class ProtectionHooks {
    private ProtectionHooks() {
    }

    public static boolean shouldCancelPush(Entity first, Entity second) {
        return isProtectedPlayer(first) || isProtectedPlayer(second);
    }

    private static boolean isProtectedPlayer(Entity entity) {
        return entity instanceof ServerPlayer player && PlayerProtectionState.isProtected(player);
    }
}
