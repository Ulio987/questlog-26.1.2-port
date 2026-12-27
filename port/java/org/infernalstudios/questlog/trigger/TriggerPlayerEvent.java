package org.infernalstudios.questlog.trigger;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TriggerPlayerEvent {
    public static final class Tick implements TriggerEvent {
        public final Player player;
        public Tick(Player player) {
            this.player = player;
        }
    }
    public static final class Craft implements TriggerEvent {
        public final Player player;
        public final ItemStack outputItem;
        public Craft(Player player, ItemStack outputItem) {
            this.player = player;
            this.outputItem = outputItem;
        }
    }
    public static final class Enchant implements TriggerEvent {
        public final Player player;
        public final ItemStack item;
        public Enchant(Player player, ItemStack item) {
            this.player = player;
            this.item = item;
        }
    }
}
