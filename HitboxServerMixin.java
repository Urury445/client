package gg.keffzye.server.mixin;

import gg.keffzye.server.FeatureController;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class HitboxServerMixin {
    @Inject(method = "isWithinAttackRange", at = @At("HEAD"), cancellable = true)
    private void keffzye$expandPermittedTargetBox(
        ItemStack weaponItem, AABB targetBox, double buffer,
        CallbackInfoReturnable<Boolean> cir
    ) {
        Player self=(Player)(Object)this;
        if (!(self instanceof ServerPlayer serverPlayer)
            || !FeatureController.isEnabled(serverPlayer,"hitbox")
            || !isOtherPlayerBox(serverPlayer,targetBox)) return;

        AttackRange range=weaponItem.get(DataComponents.ATTACK_RANGE);
        if (range==null) range=AttackRange.defaultFor(serverPlayer);
        cir.setReturnValue(range.isInRange(serverPlayer,targetBox.inflate(0.35,0.20,0.35),buffer));
    }

    @Inject(method = "isWithinEntityInteractionRange", at = @At("HEAD"), cancellable = true)
    private void keffzye$expandPermittedInteractionBox(
        AABB targetBox, double buffer,
        CallbackInfoReturnable<Boolean> cir
    ) {
        Player self=(Player)(Object)this;
        if (!(self instanceof ServerPlayer serverPlayer)
            || !FeatureController.isEnabled(serverPlayer,"hitbox")
            || !isOtherPlayerBox(serverPlayer,targetBox)) return;

        double maxRange=serverPlayer.entityInteractionRange()+buffer;
        double distance=targetBox.inflate(0.35,0.20,0.35).distanceToSqr(serverPlayer.getEyePosition());
        cir.setReturnValue(distance < maxRange * maxRange);
    }

    /** Match the supplied box to a different server-side player, never the attacker or a mob. */
    private static boolean isOtherPlayerBox(ServerPlayer attacker,AABB targetBox) {
        AABB search=targetBox.inflate(0.001);
        for (Entity entity : attacker.level().getEntities(attacker,search,
                candidate -> candidate instanceof ServerPlayer && candidate != attacker)) {
            if (entity.getBoundingBox().equals(targetBox)) return true;
        }
        return false;
    }
}
