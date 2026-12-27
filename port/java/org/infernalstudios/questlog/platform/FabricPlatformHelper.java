// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.infernalstudios.questlog.platform.services.IPlatformHelper;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.infernalstudios.questlog.Questlog;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

public class FabricPlatformHelper implements IPlatformHelper {
    @Override
    public <T> void sendPacketToClient(ServerPlayer player, T packet) {
        if (packet instanceof CustomPacketPayload payload) {
            ServerPlayNetworking.send(player, payload);
        } else {
            throw new IllegalArgumentException("Packet must implement CustomPacketPayload");
        }
    }

    @Override
    public <T> void sendPacketToServer(T packet) {
        if (packet instanceof CustomPacketPayload payload) {
            ClientPlayNetworking.send(payload);
        } else {
            throw new IllegalArgumentException("Packet must implement CustomPacketPayload");
        }
    }

    @Override
    public Path getConfigDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isPhysicalClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public boolean hasOrigin(ServerPlayer player, Identifier originId) {
        if (!FabricLoader.getInstance().isModLoaded("origins")) return false;
        try {
            var key = Class.forName("io.github.apace100.origins.registry.ModComponents").getField("ORIGIN").get(null);
            var getter = java.util.Arrays.stream(key.getClass().getMethods())
                    .filter(method -> method.getName().equals("get") && method.getParameterCount() == 1
                            && method.getParameterTypes()[0].isInstance(player)).findFirst().orElseThrow();
            var component = getter.invoke(key, player);
            for (Object origin : ((java.util.Map<?,?>)component.getClass().getMethod("getOrigins").invoke(component)).values()) {
                if (Questlog.parseId(origin.getClass().getMethod("getId").invoke(origin).toString()).equals(originId)) return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    @Override
    public Collection<Identifier> getOriginIds() {
        if (!FabricLoader.getInstance().isModLoaded("origins")) return Collections.emptyList();
        try {
            List<Identifier> result = new ArrayList<>();
            for (var id : (Iterable<?>) Class.forName("io.github.apace100.origins.origin.OriginManager").getMethod("keySet").invoke(null)) {
                result.add(Questlog.parseId(id.toString()));
            }
            return result;
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
    }
}
