// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.client.gui;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public record ContextMenuItem(Component label, Runnable action, @Nullable Component tooltip) {
    public ContextMenuItem(Component label, Runnable action) {
        this(label, action, null);
    }
}
