// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.client.gui.components;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.infernalstudios.questlog.util.texture.Texture;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.infernalstudios.questlog.client.gui.QuestlogGuiSet;
import org.infernalstudios.questlog.client.gui.JournalControls;
import org.infernalstudios.questlog.util.texture.Blittable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ChapterTabButton extends AbstractButton {
    private final Identifier chapterId;
    private final QuestlogGuiSet guiSet;
    @Nullable
    private final Blittable icon;
    private final boolean isSelected;
    private final boolean isPrimary;
    private final Runnable onPress;

    public ChapterTabButton(Identifier chapterId, int x, int y, @Nullable Blittable icon, boolean isSelected, boolean isPrimary, Runnable onPress, QuestlogGuiSet guiSet, Component name) {
        super(x, y, 28, isSelected ? 29 : 23, name);
        this.chapterId = chapterId;
        this.icon = icon;
        this.isSelected = isSelected;
        this.isPrimary = isPrimary;
        this.onPress = onPress;
        this.guiSet = guiSet;
        this.setTooltip(Tooltip.create(name));
    }

    public Identifier getChapterId() {
        return this.chapterId;
    }

    @Override
    public void extractContents(@NotNull GuiGraphicsExtractor ps, int mouseX, int mouseY, float partialTicks) {
        int renderX = this.getX() - 13;
        int renderY = this.getY() - 5;

        Texture background;
        if (this.isHoveredOrFocused() && JournalControls.themed()) {
            background = this.isSelected ? this.guiSet.tabActiveHovered : this.guiSet.tabHovered;
        } else if (this.isPrimary) {
            background = this.isSelected ? this.guiSet.tabMainActive : this.guiSet.tabMain;
        } else {
            background = this.isSelected ? this.guiSet.tabSecondaryActive : this.guiSet.tabSecondary;
        }
        background.blit(ps, renderX, renderY);
        if (this.icon != null) {
            this.icon.blit(ps, this.getX() + (getWidth() - this.icon.width()) / 2, this.getY() + (22 - this.icon.height()) / 2);
        }
    }

    @Override
    public void onPress(net.minecraft.client.input.InputWithModifiers input) {
        this.onPress.run();
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
