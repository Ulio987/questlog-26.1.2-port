// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.network.packet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.infernalstudios.questlog.Questlog;
import org.jetbrains.annotations.NotNull;

public class QuestDefinitionPacket implements CustomPacketPayload {
    private static final Gson GSON = new GsonBuilder().create();

    public static final CustomPacketPayload.Type<QuestDefinitionPacket> TYPE = new CustomPacketPayload.Type<>(Questlog.id("definition"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuestDefinitionPacket> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, QuestDefinitionPacket::id,
            ByteBufCodecs.STRING_UTF8, QuestDefinitionPacket::getJsonString,
            QuestDefinitionPacket::new
    );

    private final Identifier id;
    private final JsonObject definition;

    public QuestDefinitionPacket(Identifier id, String json) {
        this(id, GSON.fromJson(json, JsonObject.class));
    }

    public QuestDefinitionPacket(Identifier id, JsonObject definition) {
        this.id = id;
        this.definition = definition;
    }

    public Identifier id() {
        return id;
    }

    public String getJsonString() {
        return GSON.toJson(this.definition);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
