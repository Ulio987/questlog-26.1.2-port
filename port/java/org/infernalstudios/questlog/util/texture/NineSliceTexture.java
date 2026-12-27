// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.util.texture;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class NineSliceTexture implements Blittable {

    private final Identifier path;
    private final int width;
    private final int height;
    private final int uOffset;
    private final int vOffset;
    private final int uvWidth;
    private final int uvHeight;
    private final int textureWidth;
    private final int textureHeight;
    private final int cornerWidth;
    private final int cornerHeight;

    public NineSliceTexture(Identifier path, int targetWidth, int targetHeight, int uOffset, int vOffset, int uvWidth, int uvHeight, int textureWidth, int textureHeight, int cornerWidth, int cornerHeight) {
        this.path = path;
        this.width = targetWidth;
        this.height = targetHeight;
        this.uOffset = uOffset;
        this.vOffset = vOffset;
        this.uvWidth = uvWidth;
        this.uvHeight = uvHeight;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.cornerWidth = cornerWidth;
        this.cornerHeight = cornerHeight;
    }

    @Override
    public int width() {
        return this.width;
    }

    @Override
    public int height() {
        return this.height;
    }

    @Override
    public void blit(GuiGraphicsExtractor ps, int x, int y) {
        int cw = this.cornerWidth;
        int ch = this.cornerHeight;

        int midW = this.width - cw * 2;
        int midH = this.height - ch * 2;

        int uvMidW = this.uvWidth - cw * 2;
        int uvMidH = this.uvHeight - ch * 2;

        blitPart(ps, x, y, cw, ch, uOffset, vOffset, cw, ch);
        if (midW > 0) blitPart(ps, x + cw, y, midW, ch, uOffset + cw, vOffset, uvMidW, ch);
        blitPart(ps, x + cw + midW, y, cw, ch, uOffset + uvWidth - cw, vOffset, cw, ch);

        if (midH > 0) blitPart(ps, x, y + ch, cw, midH, uOffset, vOffset + ch, cw, uvMidH);
        if (midW > 0 && midH > 0) blitPart(ps, x + cw, y + ch, midW, midH, uOffset + cw, vOffset + ch, uvMidW, uvMidH);
        if (midH > 0) blitPart(ps, x + cw + midW, y + ch, cw, midH, uOffset + uvWidth - cw, vOffset + ch, cw, uvMidH);

        blitPart(ps, x, y + ch + midH, cw, ch, uOffset, vOffset + uvHeight - ch, cw, ch);
        if (midW > 0) blitPart(ps, x + cw, y + ch + midH, midW, ch, uOffset + cw, vOffset + uvHeight - ch, uvMidW, ch);
        blitPart(ps, x + cw + midW, y + ch + midH, cw, ch, uOffset + uvWidth - cw, vOffset + uvHeight - ch, cw, ch);
    }

    private void blitPart(GuiGraphicsExtractor ps, int x, int y, int w, int h, int u, int v, int uvW, int uvH) {
        ps.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, this.path, x, y, u, v, w, h, uvW, uvH, this.textureWidth, this.textureHeight);
    }
}
