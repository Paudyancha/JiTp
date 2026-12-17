package dev.zanth.teleport.commands;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = "jitp")
public class JiCommand {

    @SubscribeEvent
    public static void onRegisterCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("jitp").executes(context -> {
                context.getSource().sendSystemMessage(Component.literal("jitp is running"));
                return Command.SINGLE_SUCCESS;
            })

        );
    }
}
