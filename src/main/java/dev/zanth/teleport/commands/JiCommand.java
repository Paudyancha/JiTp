package dev.zanth.teleport.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.zanth.teleport.TeleportConfig;
import dev.zanth.teleport.data.PlayerTPData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.UUID;

@EventBusSubscriber(modid = "jitp")
public class JiCommand {

    @SubscribeEvent
    public static void onRegisterCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("jitp")
            .executes(context -> {
                sendMsg(context, TeleportConfig.isTeleportAllowed());
                return Command.SINGLE_SUCCESS;
            })
            .then(Commands.literal("switch")
                .requires(src -> src.hasPermission(Commands.LEVEL_ADMINS))
                .executes(context -> {
                    sendMsg(context, !TeleportConfig.isTeleportAllowed());
                    TeleportConfig.ALLOW_TELEPORT_COMMAND.set(!TeleportConfig.isTeleportAllowed());
                    return Command.SINGLE_SUCCESS;
                })
            )
            .then(Commands.literal("set")
                .then(Commands.argument("target", EntityArgument.player())
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .requires(src -> src.hasPermission(Commands.LEVEL_ADMINS))
                        .executes(context -> {
                            UUID uuid = EntityArgument.getPlayer(context, "target").getUUID();
                            boolean enabled = BoolArgumentType.getBool(context, "enabled");

                            ServerLevel overworld = context.getSource().getServer().overworld();
                            PlayerTPData data = overworld.getDataStorage().computeIfAbsent(PlayerTPData.FACTORY, "player_tp_data");

                            if (data.hasFlag(uuid)) {
                                data.setFlag(uuid, enabled);
                            }
                            return Command.SINGLE_SUCCESS;
                        })
                    )
                )
            )
        );
    }

    private static void sendMsg(CommandContext<CommandSourceStack> context, boolean enabled) {
        context.getSource()
        .sendSystemMessage(Component.literal("JiTP is " + (enabled ? "on" : "off")));
    }
}
