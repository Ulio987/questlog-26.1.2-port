// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.compat.origins;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.infernalstudios.questlog.platform.Services;

/**
 * Server-side helper for checking whether a player has a specific origin.
 */
public final class OriginsHelper {

    private OriginsHelper() {
    }

    public static boolean hasOrigin(ServerPlayer player, Identifier originId) {
        return Services.PLATFORM.hasOrigin(player, originId);
    }
}
