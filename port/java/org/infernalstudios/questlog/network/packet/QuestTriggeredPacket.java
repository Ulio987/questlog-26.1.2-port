// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.network.packet;

import net.minecraft.resources.Identifier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.infernalstudios.questlog.Questlog;
import org.jetbrains.annotations.NotNull;

public record QuestTriggeredPacket(Identifier id) implements CustomPacketPayload {
    public static final Type<QuestTriggeredPacket> TYPE = new Type<>(Questlog.id("triggered"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuestTriggeredPacket> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, QuestTriggeredPacket::id,
            QuestTriggeredPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
