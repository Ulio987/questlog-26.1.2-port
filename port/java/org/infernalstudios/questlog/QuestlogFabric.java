// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import org.infernalstudios.questlog.networking.QuestlogPacketsFabric;

public class QuestlogFabric implements ModInitializer, ClientModInitializer {
    @Override
    public void onInitialize() {
        Questlog.init();
        QuestlogPacketsFabric.registerCommon();
        QuestlogFabricEventForwarder.init();
    }

    @Override
    public void onInitializeClient() {
        QuestlogPacketsFabric.registerClient();

        Questlog.initClient();
        KeyMappingHelper.registerKeyMapping(QuestlogClient.OPEN_SCREEN_KEY);
        QuestlogFabricEventForwarder.initClient();
    }
}
