package gg.keffzye.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class KeffzyeClient implements ClientModInitializer {
    private static KeyMapping openMenu;
    @Override public void onInitializeClient() {
        ModuleRegistry.init();
        PermissionNetworking.register();
        ClientFeatures.register();
        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.keffzye.open_menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.gui.screen() == null) client.setScreenAndShow(new KeffzyeScreen());
                else if (client.gui.screen() instanceof KeffzyeScreen) client.gui.setScreen(null);
            }
        });
    }
}
