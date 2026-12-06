package com.example.infiniteitems;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InfiniteItems implements ModInitializer {
    // Players who turned the effect OFF. Everyone else has it ON by default.
    // In-memory only: resets when the server restarts.
    private static final Set<UUID> DISABLED = ConcurrentHashMap.newKeySet();

    public static boolean isEnabled(UUID id) {
        return !DISABLED.contains(id);
    }

    private static void setEnabled(UUID id, boolean enabled) {
        if (enabled) DISABLED.remove(id); else DISABLED.add(id);
    }

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(
                Commands.literal("infiniteitems")
                    // /infiniteitems  -> flips your current setting
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        return apply(ctx, player, !isEnabled(player.getUUID()));
                    })
                    // /infiniteitems true|false -> sets it explicitly
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            return apply(ctx, player, BoolArgumentType.getBool(ctx, "enabled"));
                        }))
            )
        );
    }

    private static int apply(CommandContext<CommandSourceStack> ctx, ServerPlayer player, boolean enabled) {
        setEnabled(player.getUUID(), enabled);
        ctx.getSource().sendSuccess(
            () -> Component.literal("Infinite items: " + (enabled ? "ON" : "OFF")), false);
        return 1;
    }
}
