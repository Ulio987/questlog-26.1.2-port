// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.core.quests.objectives.misc;

import org.infernalstudios.questlog.trigger.TriggerPlayerEvent;
import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.compat.origins.OriginsHelper;
import org.infernalstudios.questlog.core.quests.objectives.Objective;
import org.infernalstudios.questlog.util.JsonUtils;

/**
 * Objective that completes when the player has a specific origin (from the Origins mod)
 * assigned.
 */
public class OriginObjective extends Objective {

    private final Identifier origin;
    private int ticksUntilCheck = 0;

    public OriginObjective(JsonObject definition) {
        super(definition);
        this.origin = Questlog.parseId(JsonUtils.getString(definition, "origin"));
    }

    @Override
    public void registerEventListeners() {
        super.registerEventListeners();
        this.addListener(TriggerPlayerEvent.Tick.class, this::onPlayerTick);
    }

    private void onPlayerTick(TriggerPlayerEvent.Tick event) {
        if (this.isCompleted() || this.getParent() == null) return;

        if (event.player instanceof ServerPlayer player
                && this.getParent().manager.player.equals(player)
                && --ticksUntilCheck <= 0) {

            if (OriginsHelper.hasOrigin(player, this.origin)) {
                this.setUnits(this.getRequiredAmount());
            }

            ticksUntilCheck = 100;
        }
    }
}
