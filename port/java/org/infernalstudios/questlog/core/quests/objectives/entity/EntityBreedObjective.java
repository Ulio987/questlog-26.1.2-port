// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.core.quests.objectives.entity;

import com.google.gson.JsonObject;
import net.minecraft.server.level.ServerPlayer;
import org.infernalstudios.questlog.trigger.TriggerEntityEvent;

public class EntityBreedObjective extends AbstractEntityObjective {

    public EntityBreedObjective(JsonObject definition) {
        super(definition);
    }

    @Override
    public void registerEventListeners() {
        super.registerEventListeners();
        this.addListener(TriggerEntityEvent.Breed.class, this::onEntityBreed);
    }

    private void onEntityBreed(TriggerEntityEvent.Breed event) {
        if (this.isCompleted() || this.getParent() == null) return;
        if (event.causedByPlayer instanceof ServerPlayer player &&
                this.getParent().manager.player.equals(player) &&
                (this.test(event.parentA) || this.test(event.parentB))
        ) {
            this.setUnits(this.getUnits() + 1);
        }
    }
}
