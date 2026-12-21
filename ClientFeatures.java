package gg.keffzye.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

public final class ClientFeatures {
    private static double savedGamma = Double.NaN;
    private static int scanTicks;
    private static final List<String> ORE_LINES = new ArrayList<>();
    private static final Set<Player> GLOWING_BY_US = Collections.newSetFromMap(new WeakHashMap<>());
    private ClientFeatures() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                restoreGamma(client);
                clearGlow();
                ORE_LINES.clear();
                return;
            }

            boolean fullbright = ModuleRegistry.enabled("fullbright");
            if (fullbright) {
                if (Double.isNaN(savedGamma)) savedGamma = client.options.gamma().get();
                client.options.gamma().set(16.0);
            } else {
                restoreGamma(client);
            }

            boolean esp = ModuleRegistry.enabled("esp") || ModuleRegistry.enabled("player_highlight");
            for (Player p : client.level.players()) {
                if (p == client.player) continue;
                if (esp) {
                    p.setGlowingTag(true);
                    GLOWING_BY_US.add(p);
                } else if (GLOWING_BY_US.remove(p)) {
                    p.setGlowingTag(false);
                }
            }

            if (ModuleRegistry.enabled("xray") && ++scanTicks >= 20) {
                scanTicks = 0;
                scanOres(client);
            } else if (!ModuleRegistry.enabled("xray")) {
                ORE_LINES.clear();
            }
        });

        HudElementRegistry.attachElementAfter(
            VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath("keffzye","status_hud"),
            (graphics, delta) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null) return;
                int y = 8;
                if (ModuleRegistry.enabled("coordinates")) {
                    var p = mc.player.blockPosition();
                    graphics.text(mc.font, "XYZ " + p.getX() + " / " + p.getY() + " / " + p.getZ(),
                        6, y, 0xFFE7D8FF, true);
                    y += 12;
                }
                if (ModuleRegistry.enabled("xray")) {
                    graphics.text(mc.font, "ORE SCANNER", 6, y, 0xFFB88CFF, true);
                    y += 11;
                    for (String line : ORE_LINES) {
                        graphics.text(mc.font, line, 6, y, 0xFFFFFFFF, true);
                        y += 10;
                    }
                }
            });
    }

    private static void restoreGamma(Minecraft client) {
        if (!Double.isNaN(savedGamma)) {
            client.options.gamma().set(savedGamma);
            savedGamma = Double.NaN;
        }
    }

    private static void clearGlow() {
        for (Player p : GLOWING_BY_US) p.setGlowingTag(false);
        GLOWING_BY_US.clear();
    }

    private static void scanOres(Minecraft mc) {
        ORE_LINES.clear();
        Player player = mc.player;
        BlockPos origin = player.blockPosition();
        List<OreHit> hits = new ArrayList<>();
        int radius = 20;
        for (int x=-radius; x<=radius; x++) {
            for (int y=-8; y<=8; y++) {
                for (int z=-radius; z<=radius; z++) {
                    BlockPos pos = origin.offset(x,y,z);
                    if (!mc.level.hasChunkAt(pos)) continue;
                    BlockState state = mc.level.getBlockState(pos);
                    String ore = oreName(state);
                    if (ore != null) {
                        double distance = player.distanceToSqr(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5);
                        hits.add(new OreHit(ore,pos.immutable(),distance));
                    }
                }
            }
        }
        hits.sort(Comparator.comparingDouble(OreHit::distance));
        for (int i=0; i<Math.min(6,hits.size()); i++) {
            OreHit h=hits.get(i);
            ORE_LINES.add(h.name()+" "+h.pos().getX()+" "+h.pos().getY()+" "+h.pos().getZ());
        }
    }

    private static String oreName(BlockState state) {
        if (state.is(BlockTags.DIAMOND_ORES)) return "Diamond";
        if (state.is(BlockTags.EMERALD_ORES)) return "Emerald";
        if (state.is(BlockTags.GOLD_ORES)) return "Gold";
        if (state.is(BlockTags.IRON_ORES)) return "Iron";
        if (state.is(BlockTags.COPPER_ORES)) return "Copper";
        if (state.is(BlockTags.REDSTONE_ORES)) return "Redstone";
        if (state.is(BlockTags.LAPIS_ORES)) return "Lapis";
        if (state.is(BlockTags.COAL_ORES)) return "Coal";
        if (state.is(Blocks.ANCIENT_DEBRIS)) return "Debris";
        return null;
    }

    private record OreHit(String name, BlockPos pos, double distance) {}
}
