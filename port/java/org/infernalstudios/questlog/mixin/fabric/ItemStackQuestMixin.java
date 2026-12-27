package org.infernalstudios.questlog.mixin.fabric;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.infernalstudios.questlog.core.quests.objectives.ObjectiveListeners;
import org.infernalstudios.questlog.trigger.TriggerPlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
abstract class ItemStackQuestMixin {
    @Inject(method = "onCraftedBy", at = @At("HEAD"))
    private void questlog$onCraftedBy(Player player, int amount, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer && amount > 0)) return;
        ObjectiveListeners.post(new TriggerPlayerEvent.Craft(player, ((ItemStack) (Object) this).copyWithCount(amount)));
    }
}
