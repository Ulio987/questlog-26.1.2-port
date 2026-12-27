package org.infernalstudios.questlog.mixin.fabric;

import net.minecraft.advancements.criterion.TameAnimalTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Animal;
import org.infernalstudios.questlog.core.quests.objectives.ObjectiveListeners;
import org.infernalstudios.questlog.trigger.TriggerEntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TameAnimalTrigger.class)
abstract class TameAnimalTriggerQuestMixin {
    @Inject(method = "trigger", at = @At("HEAD"))
    private void questlog$trigger(ServerPlayer player, Animal animal, CallbackInfo ci) {
        ObjectiveListeners.post(new TriggerEntityEvent.TameAnimal(player, animal));
    }
}
