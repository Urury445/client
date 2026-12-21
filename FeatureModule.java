package gg.keffzye.client;

import gg.keffzye.common.FeatureTogglePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class FeatureModule {
    private final String id, category;
    private volatile boolean enabled;
    FeatureModule(String id,String category) { this.id=id; this.category=category; }
    public String id(){return id;} public String category(){return category;} public boolean enabled(){return enabled;}
    public boolean permitted(){return PermissionState.allowed(id);}
    public void toggle() {
        if (!permitted() || !ClientPlayNetworking.canSend(FeatureTogglePayload.TYPE)) return;
        enabled=!enabled;
        setLocal(enabled);
        ClientPlayNetworking.send(new FeatureTogglePayload(id,enabled));
    }
    void setLocal(boolean value){
        boolean changed = enabled != value;
        enabled=value;
        if (changed && id.equals("xray") && Minecraft.getInstance().levelExtractor != null) {
            Minecraft.getInstance().levelExtractor.allChanged();
        }
    }
}
