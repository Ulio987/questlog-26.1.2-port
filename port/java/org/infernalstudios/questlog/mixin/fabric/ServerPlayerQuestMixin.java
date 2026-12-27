package org.infernalstudios.questlog.mixin.fabric;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.infernalstudios.questlog.core.quests.objectives.ObjectiveListeners;
import org.infernalstudios.questlog.trigger.TriggerEntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerQuestMixin {
    @Inject(method = "onEffectAdded", at = @At("HEAD"))
    private void questlog$onEffectAdded(MobEffectInstance effect, Entity source, CallbackInfo ci) {
        ObjectiveListeners.post(new TriggerEntityEvent.EffectAdded((ServerPlayer) (Object) this, effect));
    }
    @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("RETURN"))
    private void questlog$drop(ItemStack stack, boolean random, boolean trace, CallbackInfoReturnable<ItemEntity> ci) {
        if (ci.getReturnValue() == null) return;
        ObjectiveListeners.post(new TriggerEntityEvent.TossItem((ServerPlayer) (Object) this, ci.getReturnValue().getItem()));
    }
}
