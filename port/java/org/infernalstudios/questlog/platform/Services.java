// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.platform;

import org.infernalstudios.questlog.platform.services.IPlatformHelper;

public class Services {

    public static final IPlatformHelper PLATFORM = new FabricPlatformHelper();
}
