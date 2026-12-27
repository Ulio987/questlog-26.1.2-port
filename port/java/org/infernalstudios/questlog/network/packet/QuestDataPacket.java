// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.network.packet;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.infernalstudios.questlog.Questlog;
import org.jetbrains.annotations.NotNull;

public record QuestDataPacket(Identifier id, CompoundTag data) implements CustomPacketPayload {
    public static final Type<QuestDataPacket> TYPE = new Type<>(Questlog.id("data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuestDataPacket> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, QuestDataPacket::id,
            ByteBufCodecs.COMPOUND_TAG, QuestDataPacket::data,
            QuestDataPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
