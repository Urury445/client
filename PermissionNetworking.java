package gg.keffzye.client;

import gg.keffzye.common.PermissionGrantPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public final class PermissionNetworking {
    private PermissionNetworking() {}
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(PermissionGrantPayload.TYPE,
            (payload, context) -> context.client().execute(() ->
                PermissionState.set(payload.moduleId(), payload.allowed())));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
            PermissionState.clear());
    }
}
