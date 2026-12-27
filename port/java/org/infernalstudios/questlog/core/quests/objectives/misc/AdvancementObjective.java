// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.core.quests.objectives.misc;

import org.infernalstudios.questlog.trigger.TriggerPlayerEvent;
import com.google.gson.JsonObject;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.core.quests.objectives.Objective;
import org.infernalstudios.questlog.util.JsonUtils;

public class AdvancementObjective extends Objective {

    private final Identifier advancement;
    private int ticksUntilCheck = 0;

    public AdvancementObjective(JsonObject definition) {
        super(definition);
        this.advancement = Questlog.parseId(JsonUtils.getString(definition, "advancement"));
    }

    @Override
    public void registerEventListeners() {
        super.registerEventListeners();
        this.addListener(TriggerPlayerEvent.Tick.class, this::onPlayerTick);
    }

    private void onPlayerTick(TriggerPlayerEvent.Tick event) {
        if (this.isCompleted() || this.getParent() == null) return;

        // Check once per second (20 ticks) to maintain performance
        if (event.player instanceof ServerPlayer player && this.getParent().manager.player.equals(player) && --ticksUntilCheck <= 0) {
            AdvancementHolder advancementNode = player.level().getServer().getAdvancements().get(this.advancement);

            if (advancementNode != null && player.getAdvancements().getOrStartProgress(advancementNode).isDone()) {
                this.setUnits(this.getUnits() + 1);
            }

            ticksUntilCheck = 20;
        }
    }
}
