// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.util.texture;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface Blittable {
    int width();

    int height();

    void blit(GuiGraphicsExtractor ps, int x, int y);
}
