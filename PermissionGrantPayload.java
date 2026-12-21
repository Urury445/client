package gg.keffzye.common;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record PermissionGrantPayload(String moduleId, boolean allowed) implements CustomPacketPayload {
    public static final Type<PermissionGrantPayload> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath("keffzye", "permission_grant"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PermissionGrantPayload> CODEC =
        StreamCodec.composite(
            ByteBufCodecs.stringUtf8(64), PermissionGrantPayload::moduleId,
            ByteBufCodecs.BOOL, PermissionGrantPayload::allowed,
            PermissionGrantPayload::new
        );
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
