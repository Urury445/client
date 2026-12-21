package gg.keffzye.common;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class KeffzyeCommon implements ModInitializer {
    private static boolean registered;

    @Override public synchronized void onInitialize() {
        // Both companion jars may be present in an integrated single-player JVM.
        if (registered) return;
        registered = true;
        PayloadTypeRegistry.serverboundPlay().register(FeatureTogglePayload.TYPE, FeatureTogglePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PermissionGrantPayload.TYPE, PermissionGrantPayload.CODEC);
    }
}
