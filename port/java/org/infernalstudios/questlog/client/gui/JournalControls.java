// Added for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.util.texture.NineSliceTexture;

/** Questlog-only controls. The six 16 px samples share one replaceable atlas. */
public final class JournalControls {
    private static final Identifier SHEET = Questlog.id("textures/gui/journal_controls.png");
    public static final int INK = 0xFF493620;
    private JournalControls() {}

    // Resolve at draw time so a resource reload also switches already-open screens.
    public static boolean themed() {
        return Minecraft.getInstance().getResourceManager().getResource(SHEET).isPresent();
    }

    /** Round the half pixel up on even-height buttons with the game font's 9 px line box. */
    public static int centeredTextY(int y, int height, int lineHeight) {
        return y + Math.round((height - lineHeight) * 0.5f);
    }

    public static Component yesNo(boolean value) {
        return Component.translatable(value ? "gui.yes" : "gui.no");
    }

    public static Component toggle(String option, boolean value) {
        return Component.translatable("questlog.journal." + option, yesNo(value));
    }

    private static void draw(GuiGraphicsExtractor graphics, int index, int x, int y, int w, int h) {
        if (w < 6 || h < 6) return;
        if (!themed()) {
            if (index == 5) {
                graphics.fill(x, y, x + w, y + h, 0x80FFFFFF);
                return;
            }
            if (index < 3) {
                var atlas = QuestlogGuiSet.DEFAULT.peripheralLoc;
                new NineSliceTexture(atlas, w, h, index == 1 ? 122 : 46, 65, 54, 18, 256, 256, 4, 4).blit(graphics, x, y);
                if (index == 2) graphics.fill(x+1, y+1, x+w-1, y+h-1, 0x60847462);
            } else {
                graphics.fill(x, y, x+w, y+h, index == 4 ? 0xFF536994 : 0xFF745738);
                graphics.fill(x+1, y+1, x+w-1, y+h-1, 0xFFFFF3DC);
            }
            return;
        }
        new NineSliceTexture(SHEET, w, h, index * 16, 0, 16, 16, 96, 16, 3, 3).blit(graphics, x, y);
    }

    public static void field(GuiGraphicsExtractor graphics, AbstractWidget field) {
        draw(graphics, field.isFocused() ? 4 : 3, field.getX(), field.getY(), field.getWidth(), field.getHeight());
    }

    public static MultiLineEditBox.Builder multiline() {
        return MultiLineEditBox.builder().setShowBackground(false).setTextShadow(false).setTextColor(INK).setCursorColor(INK);
    }

    public static void highlight(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
        draw(graphics, 5, x, y, w, h);
    }

    public static void menu(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
        draw(graphics, 0, x - 2, y - 2, w + 4, h + 4);
    }

    public static Builder button(Component message, Button.OnPress press) {
        return new Builder(message, press);
    }

    public record Builder(Component message, Button.OnPress press) {
        public Button size(int w, int h) { return bounds(0, 0, w, h); }
        public Button bounds(int x, int y, int w, int h) { return new PaperButton(x, y, w, h, message, press); }
    }

    private static final class PaperButton extends Button {
        PaperButton(int x, int y, int width, int height, Component message, Button.OnPress press) {
            super(x, y, width, height, message, press, DEFAULT_NARRATION);
        }
        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
            draw(graphics, !active ? 2 : isHoveredOrFocused() ? 1 : 0, getX(), getY(), getWidth(), getHeight());
            int color = active ? INK : 0xFF786D5E;
            var font = Minecraft.getInstance().font;
            int width = font.width(getMessage());
            if (width > getWidth() - 6) {
                extractScrollingStringOverContents(graphics.textRenderer(), getMessage().copy().withColor(color & 0xFFFFFF), 3);
            } else {
                graphics.text(font, getMessage(), getX() + (getWidth() - width) / 2,
                        centeredTextY(getY(), getHeight(), font.lineHeight), color, false);
            }
        }
    }
}
