package gg.keffzye.server;

import gg.keffzye.common.FeatureTogglePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class KeffzyeServer implements ModInitializer {
    @Override public void onInitialize() {
        PermissionConfig.load();
        ServerPlayNetworking.registerGlobalReceiver(FeatureTogglePayload.TYPE, (payload, context) ->
            context.server().execute(() -> FeatureController.toggle(context.player(),payload.moduleId(),payload.enabled())));
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server) ->
            PermissionSync.send(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server) ->
            FeatureController.clear(handler.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer,newPlayer,alive) ->
            FeatureController.restore(newPlayer));
        FeatureController.registerTick();
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (var player : server.getPlayerList().getPlayers()) FeatureController.clear(player);
        });
    }
}
