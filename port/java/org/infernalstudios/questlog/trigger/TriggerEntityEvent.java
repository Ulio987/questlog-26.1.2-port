package org.infernalstudios.questlog.trigger;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;

public final class TriggerEntityEvent {
    public static final class Breed implements TriggerEvent {
        public final Entity causedByPlayer;
        public final Entity parentA;
        public final Entity parentB;
        public Breed(Entity causedByPlayer, Entity parentA, Entity parentB) {
            this.causedByPlayer = causedByPlayer;
            this.parentA = parentA;
            this.parentB = parentB;
        }
    }
    public static final class TameAnimal implements TriggerEvent {
        public final Entity causedByPlayer;
        public final Entity entity;
        public TameAnimal(Entity causedByPlayer, Entity entity) {
            this.causedByPlayer = causedByPlayer;
            this.entity = entity;
        }
    }
    public static final class Death implements TriggerEvent {
        public final Entity entity;
        public final DamageSource damageSource;
        public Death(Entity entity, DamageSource damageSource) {
            this.entity = entity;
            this.damageSource = damageSource;
        }
    }
    public static final class EffectAdded implements TriggerEvent {
        public final Entity entity;
        public final MobEffectInstance effect;
        public EffectAdded(Entity entity, MobEffectInstance effect) {
            this.entity = entity;
            this.effect = effect;
        }
    }
    public static final class UseItem implements TriggerEvent {
        public final Entity entity;
        public final ItemStack item;
        public UseItem(Entity entity, ItemStack item) {
            this.entity = entity;
            this.item = item;
        }
    }
    public static final class TossItem implements TriggerEvent {
        public final Entity entity;
        public final ItemStack item;
        public TossItem(Entity entity, ItemStack item) {
            this.entity = entity;
            this.item = item;
        }
    }
}
