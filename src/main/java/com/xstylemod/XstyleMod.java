package com.xstylemod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.Commands;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod("xstylemod")
public class XstyleMod {

    private static Map<String, String> playerRanks = new HashMap<>();

    public XstyleMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    private static final Map<String, String> PREFIXES = Map.of(
            "Xstyle", "§a[Xstyle] §r",
            "Kitty", "§d[Kitty] §r",
            "Admin", "§c[Admin] §r"
    );

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("setrank")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("player", net.minecraft.commands.arguments.EntityArgument.player())
                    .then(Commands.argument("group", net.minecraft.commands.arguments.StringArgumentType.word())
                        .executes(ctx -> {
                            ServerPlayer player = net.minecraft.commands.arguments.EntityArgument.getPlayer(ctx, "player");
                            String group = net.minecraft.commands.arguments.StringArgumentType.getString(ctx, "group");
                            if (!PREFIXES.containsKey(group)) return 0;
                            playerRanks.put(player.getName().getString(), group);
                            ctx.getSource().sendSuccess(
                                net.minecraft.network.chat.Component.literal(player.getName().getString() + " теперь в группе " + group), true
                            );
                            return 1;
                        })
                    )
                )
        );

        event.getDispatcher().register(
            Commands.literal("tp")
                .then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.player())
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        String rank = playerRanks.get(player.getName().getString());
                        if ("Xstyle".equals(rank) || "Kitty".equals(rank) || player.hasPermissions(2)) {
                            ServerPlayer target = net.minecraft.commands.arguments.EntityArgument.getPlayer(ctx, "target");
                            player.teleportTo(target.getX(), target.getY(), target.getZ());
                            ctx.getSource().sendSuccess(
                                net.minecraft.network.chat.Component.literal("Телепортировано к " + target.getName().getString()), false
                            );
                            return 1;
                        } else {
                            ctx.getSource().sendFailure(
                                net.minecraft.network.chat.Component.literal("У вас нет доступа к этой команде!")
                            );
                            return 0;
                        }
                    })
                )
        );
    }

    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        String rank = playerRanks.getOrDefault(player.getName().getString(), "");
        String prefix = PREFIXES.getOrDefault(rank, "");
        event.setComponent(net.minecraft.network.chat.Component.literal(prefix + event.getMessage()));
    }
}