// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.core.quests.objectives.misc;

import org.infernalstudios.questlog.trigger.TriggerEntityEvent;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.core.quests.objectives.Objective;
import org.infernalstudios.questlog.util.CachedValue;
import org.infernalstudios.questlog.util.JsonUtils;

public class EffectAddedObjective extends Objective {

    private final CachedValue<MobEffect> effect;
    private final Identifier effectId;

    public EffectAddedObjective(JsonObject definition) {
        super(definition);
        String effectStr = JsonUtils.getString(definition, "effect");
        this.effectId = effectStr.contains(":") ? Identifier.tryParse(effectStr) : Questlog.id("minecraft", effectStr);
        this.effect = new CachedValue<>(() ->
                this.effectId != null ? BuiltInRegistries.MOB_EFFECT.getValue(this.effectId) : null
        );
    }

    @Override
    public void registerEventListeners() {
        super.registerEventListeners();
        this.addListener(TriggerEntityEvent.EffectAdded.class, this::onEffectAdded);
    }

    private void onEffectAdded(TriggerEntityEvent.EffectAdded event) {
        if (this.isCompleted() || this.getParent() == null) return;
        if (event.entity instanceof ServerPlayer player && this.getParent().manager.player.equals(player)) {
            MobEffect eventEffect = event.effect.getEffect().value();
            if ((this.effect.get() != null && eventEffect.equals(this.effect.get())) ||
                    (this.effectId != null && this.effectId.equals(BuiltInRegistries.MOB_EFFECT.getKey(eventEffect)))) {
                this.setUnits(this.getUnits() + 1);
            }
        }
    }
}
