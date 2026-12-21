package gg.keffzye.common;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record FeatureTogglePayload(String moduleId, boolean enabled) implements CustomPacketPayload {
    public static final Type<FeatureTogglePayload> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath("keffzye", "feature_toggle"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FeatureTogglePayload> CODEC =
        StreamCodec.composite(
            ByteBufCodecs.stringUtf8(64), FeatureTogglePayload::moduleId,
            ByteBufCodecs.BOOL, FeatureTogglePayload::enabled,
            FeatureTogglePayload::new
        );
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
