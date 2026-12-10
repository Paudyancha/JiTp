package dev.zanth.teleport.event;

import dev.zanth.teleport.JiTP;
import dev.zanth.teleport.TeleportConfig;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;

@EventBusSubscriber(modid = JiTP.MOD_ID)
public class ConfigListener {
    @SubscribeEvent
    public static void onConfigLoad(ModConfigEvent.Loading event) {
        JiTP.LOGGER.info("Transmission permission {} opened", TeleportConfig.isTeleportAllowed() ? "has been" : "not");
    }
}
