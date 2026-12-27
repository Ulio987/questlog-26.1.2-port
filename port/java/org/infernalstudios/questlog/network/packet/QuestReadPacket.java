// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.network.packet;

import net.minecraft.resources.Identifier;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.core.QuestManager;
import org.infernalstudios.questlog.core.ServerPlayerManager;
import org.infernalstudios.questlog.event.events.QuestEvent;
import org.infernalstudios.questlog.network.IPacketContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record QuestReadPacket(Identifier id) implements CustomPacketPayload {
    public static final Type<QuestReadPacket> TYPE = new Type<>(Questlog.id("read"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuestReadPacket> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, QuestReadPacket::id,
            QuestReadPacket::new
    );

    public static void handle(QuestReadPacket packet, IPacketContext ctx) {
        QuestManager manager = ServerPlayerManager.INSTANCE.getManagerByPlayer(Objects.requireNonNull(ctx.getSender()));
        if (manager.getQuest(packet.id) == null) return;
        Questlog.EVENTS.post(new QuestEvent.Read(manager.player, manager.getQuest(packet.id), true));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
