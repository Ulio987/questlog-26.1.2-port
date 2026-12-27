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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record QuestSyncPacket(Map<Identifier, String> definitions,
                              Map<Identifier, String> chapterDefinitions,
                              Map<Identifier, CompoundTag> data,
                              List<Identifier> advancements) implements CustomPacketPayload {
    public static final Type<QuestSyncPacket> TYPE = new Type<>(Questlog.id("sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuestSyncPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public @NotNull QuestSyncPacket decode(@NotNull RegistryFriendlyByteBuf buf) {
            Map<Identifier, String> defs = readMap(buf, ByteBufCodecs.STRING_UTF8);
            Map<Identifier, String> chapters = readMap(buf, ByteBufCodecs.STRING_UTF8);
            Map<Identifier, CompoundTag> data = readMap(buf, ByteBufCodecs.COMPOUND_TAG);
            List<Identifier> advancements = readList(buf);
            return new QuestSyncPacket(defs, chapters, data, advancements);
        }

        @Override
        public void encode(@NotNull RegistryFriendlyByteBuf buf, QuestSyncPacket packet) {
            writeMap(buf, packet.definitions(), ByteBufCodecs.STRING_UTF8);
            writeMap(buf, packet.chapterDefinitions(), ByteBufCodecs.STRING_UTF8);
            writeMap(buf, packet.data(), ByteBufCodecs.COMPOUND_TAG);
            writeList(buf, packet.advancements());
        }

        private List<Identifier> readList(RegistryFriendlyByteBuf buf) {
            List<Identifier> list = new ArrayList<>();
            int size = buf.readVarInt();
            for (int i = 0; i < size; i++) {
                list.add(Identifier.STREAM_CODEC.decode(buf));
            }
            return list;
        }

        private void writeList(RegistryFriendlyByteBuf buf, List<Identifier> list) {
            buf.writeVarInt(list.size());
            for (Identifier rl : list) {
                Identifier.STREAM_CODEC.encode(buf, rl);
            }
        }

        private <V> Map<Identifier, V> readMap(RegistryFriendlyByteBuf buf, StreamCodec<? super RegistryFriendlyByteBuf, V> valueCodec) {
            Map<Identifier, V> map = new HashMap<>();
            int size = buf.readVarInt();
            for (int i = 0; i < size; i++) {
                map.put(Identifier.STREAM_CODEC.decode(buf), valueCodec.decode(buf));
            }
            return map;
        }

        private <V> void writeMap(RegistryFriendlyByteBuf buf, Map<Identifier, V> map, StreamCodec<? super RegistryFriendlyByteBuf, V> valueCodec) {
            buf.writeVarInt(map.size());
            for (Map.Entry<Identifier, V> entry : map.entrySet()) {
                Identifier.STREAM_CODEC.encode(buf, entry.getKey());
                valueCodec.encode(buf, entry.getValue());
            }
        }
    };

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
