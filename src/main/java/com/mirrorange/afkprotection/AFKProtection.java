package com.mirrorange.afkprotection;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(AFKProtection.MODID)
public class AFKProtection {
    public static final String MODID = "afkprotection";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AFKProtection(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, AFKProtectionConfig.SERVER_SPEC);
        NeoForge.EVENT_BUS.register(AFKProtectionEvents.class);
    }
}
