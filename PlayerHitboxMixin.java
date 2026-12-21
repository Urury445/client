package gg.keffzye.client.mixin;

import gg.keffzye.client.ModuleRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class PlayerHitboxMixin {
    @Inject(method="getBoundingBox", at=@At("RETURN"), cancellable=true)
    private void keffzye$expandOtherPlayers(CallbackInfoReturnable<AABB> cir) {
        Entity self=(Entity)(Object)this;
        Minecraft mc=Minecraft.getInstance();
        if (ModuleRegistry.enabled("hitbox") && self instanceof Player && self != mc.player) {
            cir.setReturnValue(cir.getReturnValue().inflate(0.35,0.20,0.35));
        }
    }
}
