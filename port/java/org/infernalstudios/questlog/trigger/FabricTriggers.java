package org.infernalstudios.questlog.trigger;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import org.infernalstudios.questlog.core.ServerPlayerManager;
import org.infernalstudios.questlog.core.quests.objectives.ObjectiveListeners;

public final class FabricTriggers {
    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ObjectiveListeners.post(new TriggerPlayerEvent.Tick(player));
            }
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, player, alive) -> {
            if (ServerPlayerManager.INSTANCE != null) ServerPlayerManager.INSTANCE.getManagerIfPresent(player);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) ->
                ObjectiveListeners.post(new TriggerEntityEvent.Death(entity, source)));
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) ->
                ObjectiveListeners.post(new TriggerBlockEvent.Break(player, state)));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (player instanceof ServerPlayer && !player.isSpectator()) {
                ObjectiveListeners.post(new TriggerBlockEvent.Interact(player, world.getBlockState(hit.getBlockPos()), player.getItemInHand(hand)));
            }
            return InteractionResult.PASS;
        });
    }
}
