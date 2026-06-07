package com.mirrorange.afkprotection;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class AFKProtectionEvents {
    private AFKProtectionEvents() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        AFKProtectionCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerProtectionState.update(player);
            if (PlayerProtectionState.isProtected(player)) {
                player.setDeltaMovement(0.0, player.getDeltaMovement().y, 0.0);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PlayerProtectionState.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Mob mob && mob.getTarget() instanceof ServerPlayer player
                && PlayerProtectionState.isProtected(player)) {
            mob.setTarget(null);
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && PlayerProtectionState.isProtected(player)
                && isCausedByPlayer(event.getSource())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && PlayerProtectionState.isProtected(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Mob && event.getNewAboutToBeSetTarget() instanceof ServerPlayer player
                && PlayerProtectionState.isProtected(player)) {
            event.setNewAboutToBeSetTarget(null);
        }
    }

    private static boolean isCausedByPlayer(DamageSource source) {
        Entity causingEntity = source.getEntity();
        Entity directEntity = source.getDirectEntity();
        return causingEntity instanceof Player || directEntity instanceof Player;
    }
}
