package org.infernalstudios.questlog.trigger;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class TriggerBlockEvent {
    public static final class Place implements TriggerEvent {
        public final Entity entity;
        public final BlockState state;
        public Place(Entity entity, BlockState state) {
            this.entity = entity;
            this.state = state;
        }
    }
    public static final class Break implements TriggerEvent {
        public final Entity entity;
        public final BlockState state;
        public Break(Entity entity, BlockState state) {
            this.entity = entity;
            this.state = state;
        }
    }
    public static final class Interact implements TriggerEvent {
        public final Entity entity;
        public final BlockState state;
        public final ItemStack itemStack;
        public Interact(Entity entity, BlockState state, ItemStack itemStack) {
            this.entity = entity;
            this.state = state;
            this.itemStack = itemStack;
        }
    }
    public static final class FarmlandTrample implements TriggerEvent {
        public final Entity entity;
        public final BlockState state;
        public FarmlandTrample(Entity entity, BlockState state) {
            this.entity = entity;
            this.state = state;
        }
    }
}
