package gg.keffzye.server;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class FeatureController {
    private static final Map<UUID,Set<String>> ACTIVE=new ConcurrentHashMap<>();
    private static final Map<UUID,Integer> AURA_COOLDOWN=new ConcurrentHashMap<>();
    private static final Map<UUID,Boolean> ORIGINAL_MAYFLY=new ConcurrentHashMap<>();
    private static final Map<UUID,Boolean> ORIGINAL_FLYING=new ConcurrentHashMap<>();
    private static final Identifier SPEED_ID=Identifier.fromNamespaceAndPath("keffzye","speed");
    private static final Identifier REACH_ID=Identifier.fromNamespaceAndPath("keffzye","reach");
    private static final Identifier BLOCK_REACH_ID=Identifier.fromNamespaceAndPath("keffzye","block_reach");
    private static final Identifier KNOCKBACK_ID=Identifier.fromNamespaceAndPath("keffzye","velocity");
    private FeatureController(){}

    public static void toggle(ServerPlayer player,String id,boolean enabled) {
        if(!PermissionConfig.allModuleIds().contains(id)) return;
        if(enabled && !PermissionConfig.allowed(player,id)) return;
        Set<String> flags=ACTIVE.computeIfAbsent(player.getUUID(),k->ConcurrentHashMap.newKeySet());
        if(enabled) flags.add(id); else flags.remove(id);
        applyFeature(player,id,enabled);
    }

    private static void applyFeature(ServerPlayer player,String id,boolean enabled) {
        switch(id) {
            case "fly" -> setFly(player,enabled);
            case "speed" -> modifier(player,Attributes.MOVEMENT_SPEED,SPEED_ID,enabled?0.65:0.0,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            case "reach" -> {
                modifier(player,Attributes.ENTITY_INTERACTION_RANGE,REACH_ID,enabled?3.0:0.0,AttributeModifier.Operation.ADD_VALUE);
                modifier(player,Attributes.BLOCK_INTERACTION_RANGE,BLOCK_REACH_ID,enabled?3.0:0.0,AttributeModifier.Operation.ADD_VALUE);
            }
            case "velocity" -> modifier(player,Attributes.KNOCKBACK_RESISTANCE,KNOCKBACK_ID,enabled?1.0:0.0,AttributeModifier.Operation.ADD_VALUE);
            default -> { }
        }
    }

    private static void modifier(ServerPlayer player,Holder<Attribute> attribute,Identifier id,double amount,AttributeModifier.Operation operation) {
        AttributeInstance instance=player.getAttribute(attribute);
        if(instance==null)return;
        instance.removeModifier(id);
        if(amount!=0.0) instance.addTransientModifier(new AttributeModifier(id,amount,operation));
    }

    private static void setFly(ServerPlayer player,boolean enabled) {
        UUID id=player.getUUID();
        if(enabled) {
            ORIGINAL_MAYFLY.putIfAbsent(id,player.getAbilities().mayfly);
            ORIGINAL_FLYING.putIfAbsent(id,player.getAbilities().flying);
            player.getAbilities().mayfly=true;
        } else {
            Boolean oldMayfly=ORIGINAL_MAYFLY.remove(id);
            Boolean oldFlying=ORIGINAL_FLYING.remove(id);
            if(oldMayfly!=null) player.getAbilities().mayfly=oldMayfly;
            if(oldFlying!=null) player.getAbilities().flying=oldFlying && player.getAbilities().mayfly;
        }
        player.onUpdateAbilities();
    }

    public static void restore(ServerPlayer player) {
        Set<String> flags=ACTIVE.getOrDefault(player.getUUID(),Set.of());
        if(flags.contains("fly")) {
            ORIGINAL_MAYFLY.remove(player.getUUID());
            ORIGINAL_FLYING.remove(player.getUUID());
            setFly(player,true);
        }
        if(flags.contains("speed"))
            modifier(player,Attributes.MOVEMENT_SPEED,SPEED_ID,0.65,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if(flags.contains("reach")) {
            modifier(player,Attributes.ENTITY_INTERACTION_RANGE,REACH_ID,3.0,AttributeModifier.Operation.ADD_VALUE);
            modifier(player,Attributes.BLOCK_INTERACTION_RANGE,BLOCK_REACH_ID,3.0,AttributeModifier.Operation.ADD_VALUE);
        }
        if(flags.contains("velocity"))
            modifier(player,Attributes.KNOCKBACK_RESISTANCE,KNOCKBACK_ID,1.0,AttributeModifier.Operation.ADD_VALUE);
    }

    public static boolean isEnabled(ServerPlayer player,String moduleId) {
        return ACTIVE.getOrDefault(player.getUUID(),Set.of()).contains(moduleId);
    }

    public static void registerTick() {
        ServerTickEvents.END_SERVER_TICK.register(FeatureController::tick);
    }

    private static void tick(MinecraftServer server) {
        for(ServerPlayer player:server.getPlayerList().getPlayers()) {
            Set<String> flags=ACTIVE.getOrDefault(player.getUUID(),Set.of());
            // Re-check the allowlist continuously so a revoked permission cannot
            // leave a server-side effect active until the player disconnects.
            for(String id : new HashSet<>(flags)) {
                if(!PermissionConfig.allowed(player,id)) {
                    flags.remove(id);
                    applyFeature(player,id,false);
                }
            }
            if(flags.contains("nofall")) player.fallDistance=0.0f;

            if(flags.contains("killaura")) {
                int cd=AURA_COOLDOWN.getOrDefault(player.getUUID(),0);
                if(cd>0) { AURA_COOLDOWN.put(player.getUUID(),cd-1); continue; }
                if(player.getAttackStrengthScale(0.5f)<0.92f) continue;
                LivingEntity target=findTarget(player,flags.contains("reach")?6.0:3.0);
                if(target!=null) {
                    rotateTo(player,target);
                    player.swing(InteractionHand.MAIN_HAND);
                    player.attack(target);
                    AURA_COOLDOWN.put(player.getUUID(),10);
                }
            }
        }
    }

    private static LivingEntity findTarget(ServerPlayer player,double range) {
        LivingEntity best=null;
        double bestDistance=range*range;
        for(Entity entity:player.level().getEntities(player,player.getBoundingBox().inflate(range),
                e -> e instanceof LivingEntity && e!=player && e.isAlive())) {
            LivingEntity living=(LivingEntity)entity;
            double distance=living.distanceToSqr(player);
            if(distance>=bestDistance || !player.hasLineOfSight(living)) continue;
            best=living;
            bestDistance=distance;
        }
        return best;
    }

    private static void rotateTo(ServerPlayer player,LivingEntity target) {
        var delta=target.getEyePosition().subtract(player.getEyePosition());
        double horizontal=Math.sqrt(delta.x*delta.x+delta.z*delta.z);
        float yaw=(float)(Math.toDegrees(Math.atan2(delta.z,delta.x))-90.0);
        float pitch=(float)(-Math.toDegrees(Math.atan2(delta.y,horizontal)));
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
        player.setYBodyRot(yaw);
    }

    public static void clear(ServerPlayer player) {
        ACTIVE.remove(player.getUUID());
        AURA_COOLDOWN.remove(player.getUUID());
        setFly(player,false);
        modifier(player,Attributes.MOVEMENT_SPEED,SPEED_ID,0,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        modifier(player,Attributes.ENTITY_INTERACTION_RANGE,REACH_ID,0,AttributeModifier.Operation.ADD_VALUE);
        modifier(player,Attributes.BLOCK_INTERACTION_RANGE,BLOCK_REACH_ID,0,AttributeModifier.Operation.ADD_VALUE);
        modifier(player,Attributes.KNOCKBACK_RESISTANCE,KNOCKBACK_ID,0,AttributeModifier.Operation.ADD_VALUE);
    }
}
