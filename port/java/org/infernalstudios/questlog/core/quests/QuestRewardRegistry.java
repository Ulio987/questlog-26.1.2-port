// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.core.quests;

import com.google.gson.JsonObject;
import net.minecraft.IdentifierException;
import net.minecraft.resources.Identifier;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.core.quests.rewards.*;
import org.infernalstudios.questlog.util.JsonUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public class QuestRewardRegistry {

    private static final Map<Identifier, Function<JsonObject, Reward>> REGISTRY = new HashMap<>();
    private static final Map<Identifier, EditorMetadata> METADATA = new HashMap<>();

    static {
        register(Questlog.id("questlog", "item"), ItemReward::new,
                new EditorMetadata("item", "Item ID:", "count", EditorMetadata.SuggestionType.ITEM));
        register(Questlog.id("questlog", "command"), CommandReward::new,
                new EditorMetadata("command", "Command String:", null));
        register(Questlog.id("questlog", "experience"), ExperienceReward::new,
                new EditorMetadata(null, null, "experience"));
        register(Questlog.id("questlog", "loot_table"), LootTableReward::new,
                new EditorMetadata("loot_table", "Loot Table ID:", null, EditorMetadata.SuggestionType.LOOT_TABLE));
        register(Questlog.id("questlog", "choice"), ChoiceReward::new,
                new EditorMetadata(null, null, null));
        register(Questlog.id("questlog", "random"), RandomReward::new,
                new EditorMetadata(null, null, "roll_count"));
    }

    public static Set<Identifier> getRegisteredTypes() {
        return REGISTRY.keySet();
    }

    public static void register(Identifier id, Function<JsonObject, Reward> factory, EditorMetadata metadata) {
        REGISTRY.put(id, factory);
        METADATA.put(id, metadata);
    }

    public static EditorMetadata getMetadata(Identifier id) {
        return METADATA.get(id);
    }

    public static Reward create(JsonObject definition) {
        String typeString = JsonUtils.getString(definition, "type");
        if (!typeString.contains(":")) {
            typeString = "questlog:" + typeString;
        }

        Identifier type;
        try {
            type = Questlog.parseId(typeString);
        } catch (IdentifierException e) {
            throw new IllegalStateException("Invalid reward type: " + typeString);
        }

        return QuestRewardRegistry.create(type, definition);
    }

    public static Reward create(Identifier type, JsonObject definition) {
        if (!REGISTRY.containsKey(type)) {
            throw new NullPointerException("Reward type not found: " + type);
        }

        try {
            return REGISTRY.get(type).apply(definition);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create reward of type " + type, e);
        }
    }
}
