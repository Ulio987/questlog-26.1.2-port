package org.infernalstudios.questlog.mixin.fabric;

import net.minecraft.advancements.criterion.EnchantedItemTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.infernalstudios.questlog.core.quests.objectives.ObjectiveListeners;
import org.infernalstudios.questlog.trigger.TriggerPlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantedItemTrigger.class)
abstract class EnchantedItemTriggerQuestMixin {
    @Inject(method = "trigger", at = @At("HEAD"))
    private void questlog$trigger(ServerPlayer player, ItemStack item, int cost, CallbackInfo ci) {
        ObjectiveListeners.post(new TriggerPlayerEvent.Enchant(player, item));
    }
}
