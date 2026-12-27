// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.client.gui.components.scrollable;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;
import org.infernalstudios.questlog.client.gui.components.ScrollableComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ScrollableText implements Scrollable, GuiEventListener {

    private final Font font;
    private final FormattedText text;
    private final int color;

    @Nullable
    private List<FormattedCharSequence> lines;

    private ScrollableComponent scroller;

    public ScrollableText(Font font, FormattedText text, int color) {
        this.font = font;
        this.text = text;
        this.color = color;
    }

    private int getWidth() {
        return this.scroller.width - this.scroller.getScrollbarWidth();
    }

    private List<FormattedCharSequence> getLines() {
        if (this.lines == null) {
            this.lines = this.font.split(decompose(this.text), this.getWidth());
        }

        return lines;
    }

    // this is effectively a hack, blame Mojang
    private static FormattedText decompose(FormattedText text) {
        List<FormattedText> parts = new ArrayList<>();
        StringBuilder run = new StringBuilder();
        Style[] runStyle = {Style.EMPTY};
        text.visit((style, string) -> {
            StringDecomposer.iterateFormatted(string, style, (index, charStyle, codePoint) -> {
                if (charStyle != runStyle[0] && !run.isEmpty()) {
                    parts.add(FormattedText.of(run.toString(), runStyle[0]));
                    run.setLength(0);
                }
                runStyle[0] = charStyle;
                run.appendCodePoint(codePoint);
                return true;
            });
            return Optional.empty();
        }, Style.EMPTY);
        if (!run.isEmpty()) {
            parts.add(FormattedText.of(run.toString(), runStyle[0]));
        }
        return FormattedText.composite(parts);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor ps, int mouseX, int mouseY, float partialTicks) {
        for (int i = 0; i < this.getLines().size(); i++) {
            ps.text(
                    this.font,
                    this.getLines().get(i),
                    (int) this.scroller.getXOffset(),
                    (int) this.scroller.getYOffset() + i * this.font.lineHeight, (this.color) | 0xFF000000,
                    false
            );
        }
    }

    @Nullable
    public Style getStyleAt(double mouseX, double mouseY) {
        if (this.getLines() == null || this.scroller == null) return null;

        int lineIndex = (int) mouseY / this.font.lineHeight;

        if (lineIndex >= 0 && lineIndex < this.getLines().size()) {
            if (mouseX < 0 || mouseY < 0) return null;
            float[] remaining = {(float) mouseX};
            Style[] result = {null};
            this.getLines().get(lineIndex).accept((index, style, point) -> {
                remaining[0] -= this.font.getSplitter().stringWidth(FormattedCharSequence.codepoint(point, style));
                if (remaining[0] >= 0) return true;
                result[0] = style;
                return false;
            });
            return result[0];
        }
        return null;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent mouseEvent, boolean doubleClick) {
        double mouseX = mouseEvent.x(), mouseY = mouseEvent.y();
        int button = mouseEvent.button();
        Style style = this.getStyleAt(mouseX, mouseY);
        return style != null && style.getClickEvent() != null;
    }

    @Override
    public boolean isFocused() {
        return false;
    }

    @Override
    public void setFocused(boolean b) {
    }

    @Override
    public int getHeight() {
        return this.getLines().size() * this.font.lineHeight;
    }

    @Override
    public void setScrollableComponent(ScrollableComponent component) {
        this.scroller = component;
    }
}
