// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.platform.services;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;
import java.util.Collection;

public interface IPlatformHelper {
    <T> void sendPacketToClient(ServerPlayer player, T packet);

    <T> void sendPacketToServer(T packet);

    Path getConfigDirectory();

    /**
     * Returns {@code true} when running on a physical client (including singleplayer), {@code false} on a dedicated server.
     */
    boolean isPhysicalClient();

    /**
     * Returns {@code true} when {@code player} has the given origin assigned on any layer.
     * Returns {@code false} if Origins is not installed.
     */
    boolean hasOrigin(ServerPlayer player, Identifier originId);

    /**
     * Returns all registered origin {@link Identifier} IDs available to the client,
     * or an empty collection if Origins is not installed.
     */
    Collection<Identifier> getOriginIds();
}
