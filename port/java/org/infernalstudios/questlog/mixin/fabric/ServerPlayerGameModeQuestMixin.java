package org.infernalstudios.questlog.mixin.fabric;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.infernalstudios.questlog.core.quests.objectives.ObjectiveListeners;
import org.infernalstudios.questlog.trigger.TriggerEntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeQuestMixin {
    @Inject(method = "useItem", at = @At("RETURN"))
    private void questlog$useItem(ServerPlayer player, Level world, ItemStack stack, InteractionHand hand, CallbackInfoReturnable<InteractionResult> ci) {
        if (!(ci.getReturnValue().consumesAction())) return;
        ObjectiveListeners.post(new TriggerEntityEvent.UseItem(player, stack));
    }
}
