// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.networking;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.player.Player;
import org.infernalstudios.questlog.network.IPacketContext;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.infernalstudios.questlog.network.ClientPacketHandler;
import org.infernalstudios.questlog.network.packet.*;

public class QuestlogPacketsFabric {
    public static void registerCommon() {
        // Register S2C Payloads
        PayloadTypeRegistry.clientboundPlay().register(QuestSyncPacket.TYPE, QuestSyncPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QuestDataPacket.TYPE, QuestDataPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QuestDefinitionPacket.TYPE, QuestDefinitionPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QuestRemovePacket.TYPE, QuestRemovePacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QuestTriggeredPacket.TYPE, QuestTriggeredPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QuestCompletedPacket.TYPE, QuestCompletedPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QuestOpenPacket.TYPE, QuestOpenPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QuestEditModePacket.TYPE, QuestEditModePacket.STREAM_CODEC);

        // Register C2S Payloads
        PayloadTypeRegistry.serverboundPlay().register(QuestRewardCollectPacket.TYPE, QuestRewardCollectPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(QuestReadPacket.TYPE, QuestReadPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(QuestEditSavePacket.TYPE, QuestEditSavePacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(QuestEditRemovePacket.TYPE, QuestEditRemovePacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ChapterEditSavePacket.TYPE, ChapterEditSavePacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ChapterEditRemovePacket.TYPE, ChapterEditRemovePacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(QuestResetPacket.TYPE, QuestResetPacket.STREAM_CODEC);

        // Register Server Receivers
        registerServerReceivers();
    }

    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(QuestSyncPacket.TYPE, (payload, context) -> context.client().execute(() -> ClientPacketHandler.handle(payload, createClientContext())));
        ClientPlayNetworking.registerGlobalReceiver(QuestDataPacket.TYPE, (payload, context) -> context.client().execute(() -> ClientPacketHandler.handle(payload, createClientContext())));
        ClientPlayNetworking.registerGlobalReceiver(QuestDefinitionPacket.TYPE, (payload, context) -> context.client().execute(() -> ClientPacketHandler.handle(payload, createClientContext())));
        ClientPlayNetworking.registerGlobalReceiver(QuestRemovePacket.TYPE, (payload, context) -> context.client().execute(() -> ClientPacketHandler.handle(payload, createClientContext())));
        ClientPlayNetworking.registerGlobalReceiver(QuestTriggeredPacket.TYPE, (payload, context) -> context.client().execute(() -> ClientPacketHandler.handle(payload, createClientContext())));
        ClientPlayNetworking.registerGlobalReceiver(QuestCompletedPacket.TYPE, (payload, context) -> context.client().execute(() -> ClientPacketHandler.handle(payload, createClientContext())));
        ClientPlayNetworking.registerGlobalReceiver(QuestOpenPacket.TYPE, (payload, context) -> context.client().execute(() -> ClientPacketHandler.handle(payload, createClientContext())));
        ClientPlayNetworking.registerGlobalReceiver(QuestEditModePacket.TYPE, (payload, context) -> context.client().execute(() -> ClientPacketHandler.handle(payload, createClientContext())));
    }

    private static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(QuestRewardCollectPacket.TYPE, (payload, context) -> context.server().execute(() -> QuestRewardCollectPacket.handle(payload, createServerContext(context.player()))));
        ServerPlayNetworking.registerGlobalReceiver(QuestReadPacket.TYPE, (payload, context) -> context.server().execute(() -> QuestReadPacket.handle(payload, createServerContext(context.player()))));
        ServerPlayNetworking.registerGlobalReceiver(QuestEditSavePacket.TYPE, (payload, context) -> context.server().execute(() -> QuestEditSavePacket.handle(payload, createServerContext(context.player()))));
        ServerPlayNetworking.registerGlobalReceiver(QuestEditRemovePacket.TYPE, (payload, context) -> context.server().execute(() -> QuestEditRemovePacket.handle(payload, createServerContext(context.player()))));
        ServerPlayNetworking.registerGlobalReceiver(ChapterEditSavePacket.TYPE, (payload, context) -> context.server().execute(() -> ChapterEditSavePacket.handle(payload, createServerContext(context.player()))));
        ServerPlayNetworking.registerGlobalReceiver(ChapterEditRemovePacket.TYPE, (payload, context) -> context.server().execute(() -> ChapterEditRemovePacket.handle(payload, createServerContext(context.player()))));
        ServerPlayNetworking.registerGlobalReceiver(QuestResetPacket.TYPE, (payload, context) -> context.server().execute(() -> QuestResetPacket.handle(payload, createServerContext(context.player()))));
    }

    private static IPacketContext createClientContext() {
        return new IPacketContext() {
            @Override
            public Player getSender() {
                return null;
            }

            @Override
            public Direction getDirection() {
                return Direction.SERVER_TO_CLIENT;
            }
        };
    }

    private static IPacketContext createServerContext(Player player) {
        return new IPacketContext() {
            @Override
            public Player getSender() {
                return player;
            }

            @Override
            public Direction getDirection() {
                return Direction.CLIENT_TO_SERVER;
            }
        };
    }
}
