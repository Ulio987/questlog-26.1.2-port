// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.client.gui.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.client.gui.components.ScrollableComponent;
import org.infernalstudios.questlog.client.gui.components.TextInputFocus;
import org.infernalstudios.questlog.client.gui.components.scrollable.Scrollable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EditEntryPanelScrollable implements Scrollable, GuiEventListener, NarratableEntry {
    private final QuestEditorScreen screen;
    private ScrollableComponent scroller;
    private AbstractWidget focusedWidget = null;

    public EditEntryPanelScrollable(QuestEditorScreen screen) {
        this.screen = screen;
    }

    @Override
    public int getHeight() {
        int height = 0;
        for (EntryRow row : getRows()) height += row.height();
        return height + 8;
    }

    @Override
    public void setScrollableComponent(ScrollableComponent component) {
        this.scroller = component;
    }

    private List<EntryRow> getRows() {
        List<EntryRow> rows = new ArrayList<>();
        if (screen.entryNameBox != null) {
            rows.add(new EntryRow(Component.literal("Name (Optional):"), screen.entryNameBox));
        }
        if (screen.entryNestedButton != null) {
            rows.add(new EntryRow(null, screen.entryNestedButton));
        }
        if (screen.entryTargetBox != null) {
            rows.add(new EntryRow(Component.literal(screen.getTargetFieldLabel()), screen.entryTargetBox));
        }
        if (screen.entrySlotBox != null) {
            rows.add(new EntryRow(Component.literal("Slot (Optional):"), screen.entrySlotBox));
        }
        if (screen.entryComponentsBox != null) {
            String labelStr = screen.isEntityObjective(screen.editingType) ? "Predicate (Optional):" : "Components (Optional):";
            rows.add(new EntryRow(Component.literal(labelStr), screen.entryComponentsBox));
        }
        if (screen.entryAmountBox != null) {
            rows.add(new EntryRow(Component.literal(screen.getAmountFieldLabel()), screen.entryAmountBox, screen.entryLevelsButton));
        }
        if (screen.entryIconBox != null) {
            rows.add(new EntryRow(Component.literal("Icon (Optional):"), screen.entryIconBox));
        }
        if (screen.entryAutoClaimButton != null) {
            rows.add(new EntryRow(null, screen.entryAutoClaimButton));
        }
        return rows;
    }

    private List<AbstractWidget> getWidgets() {
        List<AbstractWidget> widgets = new ArrayList<>();
        for (EntryRow row : getRows()) {
            widgets.add(row.widget);
            if (row.sideWidget != null) widgets.add(row.sideWidget);
        }
        return widgets;
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor ps, int mouseX, int mouseY, float partialTicks) {
        if (this.scroller == null) return;

        int PANEL_SPACING = 6;
        int leftWidth = 240;
        int rightWidth = 160;
        int height = 190;
        int totalWidth = leftWidth + rightWidth + PANEL_SPACING;
        int baseX = (screen.width - totalWidth) / 2;
        int baseY = (screen.height - height) / 2;
        int panel2X = baseX + leftWidth + PANEL_SPACING;
        int panel2Y = baseY;

        int startX = panel2X + 15;
        int startY = panel2Y + 28;
        int scroll = (int) this.scroller.getScrollAmount();

        int absMouseX = mouseX + (int) this.scroller.getXOffset();
        int absMouseY = mouseY + (int) this.scroller.getYOffset();
        boolean hovered = this.scroller.isMouseOver(absMouseX, absMouseY);
        int renderMouseX = hovered ? absMouseX : -9999;
        int renderMouseY = hovered ? absMouseY : -9999;

        int color = Questlog.getConfig().colors.textColor | 0xFF000000;

        List<EntryRow> rows = getRows();
        int currentY = 0;
        for (EntryRow row : rows) {
            int y = startY + currentY - scroll;
            if (row.label != null) {
                ps.text(screen.getFont(), row.label, startX, y, (color) | 0xFF000000, false);
                y += 10;
            }
            row.widget.setX(startX);
            row.widget.setY(y);
            row.widget.extractRenderState(ps, renderMouseX, renderMouseY, partialTicks);
            if (row.sideWidget != null) {
                row.sideWidget.setX(startX + row.widget.getWidth() + 5);
                row.sideWidget.setY(y);
                row.sideWidget.extractRenderState(ps, renderMouseX, renderMouseY, partialTicks);
            }
            currentY += row.height();
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent mouseEvent, boolean doubleClick) {
        double mouseX = mouseEvent.x(), mouseY = mouseEvent.y();
        int button = mouseEvent.button();
        if (this.scroller == null) return false;
        double absoluteX = mouseX + this.scroller.getXOffset();
        double absoluteY = mouseY + this.scroller.getYOffset();

        if (!this.scroller.isMouseOver(absoluteX, absoluteY)) {
            return false;
        }

        boolean anyClicked = false;
        AbstractWidget clickedWidget = null;
        for (AbstractWidget widget : getWidgets()) {
            if (widget.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(absoluteX, absoluteY, mouseEvent.buttonInfo()), doubleClick)) {
                anyClicked = true;
                clickedWidget = widget;
            }
        }

        TextInputFocus.select(this.focusedWidget, clickedWidget);
        this.focusedWidget = clickedWidget;

        return anyClicked;
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent mouseEvent) {
        double mouseX = mouseEvent.x(), mouseY = mouseEvent.y();
        int button = mouseEvent.button();
        if (this.scroller == null) return false;
        double absoluteX = mouseX + this.scroller.getXOffset();
        double absoluteY = mouseY + this.scroller.getYOffset();

        for (AbstractWidget widget : getWidgets()) {
            if (widget.mouseReleased(new net.minecraft.client.input.MouseButtonEvent(absoluteX, absoluteY, mouseEvent.buttonInfo()))) return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent mouseEvent, double dragX, double dragY) {
        double mouseX = mouseEvent.x(), mouseY = mouseEvent.y();
        int button = mouseEvent.button();
        if (this.scroller == null) return false;
        double absoluteX = mouseX + this.scroller.getXOffset();
        double absoluteY = mouseY + this.scroller.getYOffset();

        for (AbstractWidget widget : getWidgets()) {
            if (widget.mouseDragged(new net.minecraft.client.input.MouseButtonEvent(absoluteX, absoluteY, mouseEvent.buttonInfo()), dragX, dragY)) return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent keyEvent) {
        int keyCode = keyEvent.key(), scanCode = keyEvent.scancode(), modifiers = keyEvent.modifiers();
        for (AbstractWidget widget : getWidgets()) {
            if (widget.isFocused() && widget.keyPressed(keyEvent)) return true;
        }
        return false;
    }

    @Override
    public boolean keyReleased(net.minecraft.client.input.KeyEvent keyEvent) {
        int keyCode = keyEvent.key(), scanCode = keyEvent.scancode(), modifiers = keyEvent.modifiers();
        for (AbstractWidget widget : getWidgets()) {
            if (widget.isFocused() && widget.keyReleased(keyEvent)) return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharacterEvent characterEvent) {
        int codePoint = characterEvent.codepoint();
        for (AbstractWidget widget : getWidgets()) {
            if (widget.isFocused() && widget.charTyped(characterEvent)) return true;
        }
        return false;
    }

    @Override
    public boolean preeditUpdated(net.minecraft.client.input.PreeditEvent event) {
        return isFocused() && this.focusedWidget.preeditUpdated(event);
    }

    @Override
    public boolean isFocused() {
        return this.focusedWidget != null && this.focusedWidget.isFocused();
    }

    @Override
    public void setFocused(boolean focused) {
        if (!focused) {
            TextInputFocus.select(this.focusedWidget, null);
        } else if (this.focusedWidget != null) {
            TextInputFocus.select(null, this.focusedWidget);
        }
    }

    @Override
    public @NotNull NarratableEntry.NarrationPriority narrationPriority() {
        return NarratableEntry.NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput output) {
    }

    private record EntryRow(@Nullable Component label, AbstractWidget widget, @Nullable AbstractWidget sideWidget) {
        EntryRow(@Nullable Component label, AbstractWidget widget) {
            this(label, widget, null);
        }

        int height() {
            return this.label != null ? 28 : 22;
        }
    }
}
