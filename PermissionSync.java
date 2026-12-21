package gg.keffzye.server;

import gg.keffzye.common.PermissionGrantPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class PermissionSync {
    private PermissionSync(){}
    public static void send(ServerPlayer player) {
        if (!ServerPlayNetworking.canSend(player, PermissionGrantPayload.TYPE)) return;
        var allowed=PermissionConfig.permissionsFor(player);
        for(String id:PermissionConfig.allModuleIds()) {
            ServerPlayNetworking.send(player,new PermissionGrantPayload(id,allowed.contains(id)));
        }
    }
}
