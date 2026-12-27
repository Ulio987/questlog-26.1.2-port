// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.core.quests.rewards;

import com.google.gson.JsonObject;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import org.infernalstudios.questlog.util.JsonUtils;

public class CommandReward extends Reward {

    private final String command;
    private final int permissionLevel;

    public CommandReward(JsonObject definition) {
        super(definition);
        this.command = JsonUtils.getString(definition, "command");
        this.permissionLevel = JsonUtils.getOrDefault(definition, "permission_level", 2);
    }

    @Override
    public void applyReward(ServerPlayer player) {
        CommandSourceStack source = player
                .createCommandSourceStack()
                .withEntity(player)
                .withPosition(player.position())
                .withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.forLevel(net.minecraft.server.permissions.PermissionLevel.byId(this.permissionLevel)))
                .withSuppressedOutput();

        String formattedCommand = this.command
                .replace("{player}", player.getGameProfile().name())
                .replace("%player%", player.getGameProfile().name())
                .replaceAll("(?<!\\w)@p(?!\\w)", player.getGameProfile().name())
                .replaceAll("(?<!\\w)@s(?!\\w)", player.getGameProfile().name());

        player.level().getServer().getCommands().performPrefixedCommand(source, formattedCommand);

        super.applyReward(player);
    }
}
