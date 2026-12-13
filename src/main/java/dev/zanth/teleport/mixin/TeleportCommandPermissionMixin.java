package dev.zanth.teleport.mixin;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.zanth.teleport.TeleportConfig;
import dev.zanth.teleport.data.PlayerTPData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Predicate;

@Mixin(TeleportCommand.class)
public abstract class TeleportCommandPermissionMixin {

    // 这里是tp,指向自定义逻辑
    @Redirect(
        method = "register",
        at = @At(
            value = "INVOKE",
            ordinal = 0,
            target = "Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;"
                     + "requires(Ljava/util/function/Predicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;"
        )
    )
    private static ArgumentBuilder<CommandSourceStack, ?> jitp$allowTeleport(
            LiteralArgumentBuilder<CommandSourceStack> builder,
            Predicate<CommandSourceStack> requirement) {
        return jitp$applyTeleportPermission(builder, requirement);
    }

    // 这里是teleport,指向自定义逻辑
    @Redirect(
        method = "register",
        at = @At(
            value = "INVOKE",
            ordinal = 1,
            target = "Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;"
                     + "requires(Ljava/util/function/Predicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;"
        )
    )
    private static ArgumentBuilder<CommandSourceStack, ?> jitp$allowTp(
            LiteralArgumentBuilder<CommandSourceStack> builder,
            Predicate<CommandSourceStack> requirement) {
        return jitp$applyTeleportPermission(builder, requirement);
    }

    @Unique
    private static ArgumentBuilder<CommandSourceStack, ?> jitp$applyTeleportPermission(
            LiteralArgumentBuilder<CommandSourceStack> builder,
            Predicate<CommandSourceStack> requirement) {

        return builder.requires(source -> {
                boolean playerHasPermission = false;
                if (source.isPlayer()) {
                    ServerPlayer player;
                    try {
                        player = source.getPlayerOrException();
                    } catch (CommandSyntaxException e) {
                        throw new RuntimeException(e);
                    }
                    ServerLevel overworld = player.server.overworld();
                    PlayerTPData data = overworld.getDataStorage().computeIfAbsent(PlayerTPData.FACTORY, "player_tp_data");
                    playerHasPermission = data.getFlag(player.getUUID()) && TeleportConfig.isTeleportAllowed();
                }
                return playerHasPermission || requirement.test(source);
            }
        );
    }
}
