package com.mirrorange.afkprotection;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class ProtectionData extends SavedData {
    private static final String FILE_ID = AFKProtection.MODID + "_players";
    private static final String PLAYERS_TAG = "players";
    private static final SavedData.Factory<ProtectionData> FACTORY = new SavedData.Factory<>(
        ProtectionData::new,
        ProtectionData::load
    );

    private final Map<UUID, ProtectionMode> modes = new HashMap<>();

    public static ProtectionData get(net.minecraft.server.MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, FILE_ID);
    }

    private static ProtectionData load(CompoundTag tag, HolderLookup.Provider registries) {
        ProtectionData data = new ProtectionData();
        CompoundTag players = tag.getCompound(PLAYERS_TAG);

        for (String key : players.getAllKeys()) {
            try {
                UUID playerId = UUID.fromString(key);
                ProtectionMode.byName(players.getString(key)).ifPresent(mode -> {
                    if (mode != ProtectionMode.AUTO) {
                        data.modes.put(playerId, mode);
                    }
                });
            } catch (IllegalArgumentException ignored) {
                AFKProtection.LOGGER.warn("Ignoring invalid AFK protection player id '{}'", key);
            }
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag players = new CompoundTag();
        this.modes.forEach((playerId, mode) -> players.putString(playerId.toString(), mode.serializedName()));
        tag.put(PLAYERS_TAG, players);
        return tag;
    }

    public ProtectionMode getMode(UUID playerId) {
        return this.modes.getOrDefault(playerId, ProtectionMode.AUTO);
    }

    public void setMode(UUID playerId, ProtectionMode mode) {
        if (mode == ProtectionMode.AUTO) {
            this.modes.remove(playerId);
        } else {
            this.modes.put(playerId, mode);
        }

        this.setDirty();
    }
}
