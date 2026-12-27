// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.network.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.infernalstudios.questlog.Questlog;
import org.jetbrains.annotations.NotNull;

public record QuestEditModePacket(boolean enabled) implements CustomPacketPayload {
    public static final Type<QuestEditModePacket> TYPE = new Type<>(Questlog.id("edit_mode"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuestEditModePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, QuestEditModePacket::enabled,
            QuestEditModePacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
