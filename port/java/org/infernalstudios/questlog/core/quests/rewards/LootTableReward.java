// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.core.quests.rewards;

import com.google.gson.JsonObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.util.JsonUtils;
import org.infernalstudios.questlog.util.Util;

import java.util.List;
import java.util.Objects;

public class LootTableReward extends Reward {

    private static final ContextKeySet PARAM_SET = new ContextKeySet.Builder()
            .optional(LootContextParams.THIS_ENTITY)
            .optional(LootContextParams.ORIGIN)
            .optional(LootContextParams.ATTACKING_ENTITY)
            .build();

    private final Identifier lootTable;

    public LootTableReward(JsonObject definition) {
        super(definition);
        this.lootTable = Questlog.parseId(JsonUtils.getString(definition, "loot_table"));
    }

    @Override
    public void applyReward(ServerPlayer player) {
        LootTable table = Objects.requireNonNull(player.level().getServer()).reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, this.lootTable));

        if (table == LootTable.EMPTY) {
            Questlog.LOGGER.error("Loot table not found: {}", this.lootTable);
        }

        List<ItemStack> stacks = table.getRandomItems(
                new LootParams.Builder(player.level())
                        .withParameter(LootContextParams.THIS_ENTITY, player)
                        .withParameter(LootContextParams.ORIGIN, player.position())
                        .withParameter(LootContextParams.ATTACKING_ENTITY, player)
                        .create(PARAM_SET)
        );

        for (ItemStack stack : stacks) {
            Util.giveToPlayer(player, stack);
        }

        super.applyReward(player);
    }
}
