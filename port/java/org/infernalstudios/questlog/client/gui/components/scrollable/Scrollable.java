// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.client.gui.components.scrollable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import org.infernalstudios.questlog.client.gui.components.ScrollableComponent;

public interface Scrollable extends Renderable {
    int getHeight();

    default void setScrollableComponent(ScrollableComponent component) {
    }

    default void extractBackground(GuiGraphicsExtractor poseStack, int mouseX, int mouseY, float partialTicks) {
    }
}
