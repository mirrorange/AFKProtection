package com.mirrorange.afkprotection;

import java.util.Collection;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class AFKProtectionCommand {
    private static final DynamicCommandExceptionType INVALID_MODE = new DynamicCommandExceptionType(
        mode -> Component.literal("Unknown AFK protection mode: " + mode)
    );

    private AFKProtectionCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("afkprotection")
            .requires(source -> source.hasPermission(2))
            .then(Commands.argument("mode", StringArgumentType.word())
                .suggests((context, builder) -> {
                    for (ProtectionMode mode : ProtectionMode.values()) {
                        builder.suggest(mode.serializedName());
                    }
                    return builder.buildFuture();
                })
                .executes(context -> setOwnMode(context, readMode(context)))
                .then(Commands.argument("targets", EntityArgument.players())
                    .executes(context -> setTargetModes(context, readMode(context), EntityArgument.getPlayers(context, "targets")))));

        dispatcher.register(command);
        dispatcher.register(Commands.literal("afk")
            .executes(AFKProtectionCommand::requestAfk));
    }

    private static ProtectionMode readMode(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String value = StringArgumentType.getString(context, "mode");
        return ProtectionMode.byName(value).orElseThrow(() -> INVALID_MODE.create(value));
    }

    private static int setOwnMode(CommandContext<CommandSourceStack> context, ProtectionMode mode) throws CommandSyntaxException {
        return setTargetModes(context, mode, java.util.List.of(context.getSource().getPlayerOrException()));
    }

    private static int setTargetModes(CommandContext<CommandSourceStack> context, ProtectionMode mode, Collection<ServerPlayer> targets) {
        ProtectionData data = ProtectionData.get(context.getSource().getServer());
        for (ServerPlayer player : targets) {
            data.setMode(player.getUUID(), mode);
            PlayerProtectionState.update(player);
        }

        Component message = targets.size() == 1
            ? Component.literal("Set AFK protection for " + targets.iterator().next().getGameProfile().getName() + " to " + mode.serializedName())
            : Component.literal("Set AFK protection for " + targets.size() + " players to " + mode.serializedName());

        context.getSource().sendSuccess(() -> message, true);
        return targets.size();
    }

    private static int requestAfk(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        if (PlayerProtectionState.isProtected(player)) {
            context.getSource().sendSuccess(() -> Component.literal("You are already AFK."), false);
            return 0;
        }

        if (!PlayerProtectionState.requestManualAfk(player)) {
            context.getSource().sendFailure(Component.literal("AFK protection is disabled for you."));
            return 0;
        }

        int delaySeconds = AFKProtectionConfig.COMMAND_AFK_DELAY_SECONDS.get();
        context.getSource().sendSuccess(
            () -> Component.literal("Stand still for " + delaySeconds + " seconds to enter AFK."),
            false
        );
        return 1;
    }
}
