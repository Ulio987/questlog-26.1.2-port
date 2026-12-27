// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.compat.origins;

import net.minecraft.resources.Identifier;
import org.infernalstudios.questlog.platform.Services;

import java.util.Collection;

/**
 * Client-side helper for retrieving all registered origin IDs for editor auto-complete.
 */
public final class OriginsClientHelper {

    private OriginsClientHelper() {
    }

    public static Collection<Identifier> getOriginKeys() {
        return Services.PLATFORM.getOriginIds();
    }
}
