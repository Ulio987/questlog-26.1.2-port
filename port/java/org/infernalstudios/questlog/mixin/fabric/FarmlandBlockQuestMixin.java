package org.infernalstudios.questlog.mixin.fabric;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.infernalstudios.questlog.core.quests.objectives.ObjectiveListeners;
import org.infernalstudios.questlog.trigger.TriggerBlockEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmlandBlock.class)
abstract class FarmlandBlockQuestMixin {
    @Inject(method = "turnToDirt", at = @At("RETURN"))
    private static void questlog$turnToDirt(Entity entity, BlockState state, Level world, BlockPos pos, CallbackInfo ci) {
        if (!(entity instanceof ServerPlayer && !world.getBlockState(pos).is(state.getBlock()))) return;
        ObjectiveListeners.post(new TriggerBlockEvent.FarmlandTrample(entity, state));
    }
}
