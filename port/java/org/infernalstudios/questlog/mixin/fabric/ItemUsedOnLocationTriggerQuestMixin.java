package org.infernalstudios.questlog.mixin.fabric;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.criterion.ItemUsedOnLocationTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemInstance;
import org.infernalstudios.questlog.core.quests.objectives.ObjectiveListeners;
import org.infernalstudios.questlog.trigger.TriggerBlockEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemUsedOnLocationTrigger.class)
abstract class ItemUsedOnLocationTriggerQuestMixin {
    @Inject(method = "trigger", at = @At("HEAD"))
    private void questlog$trigger(ServerPlayer player, BlockPos pos, ItemInstance item, CallbackInfo ci) {
        if (!((Object) this == CriteriaTriggers.PLACED_BLOCK)) return;
        ObjectiveListeners.post(new TriggerBlockEvent.Place(player, player.level().getBlockState(pos)));
    }
}
