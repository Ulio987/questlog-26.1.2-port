// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.client.gui.components;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import org.infernalstudios.questlog.Questlog;
import org.infernalstudios.questlog.QuestlogClient;
import org.infernalstudios.questlog.QuestlogClientEvents;
import org.infernalstudios.questlog.client.gui.QuestlogGuiSet;
import org.infernalstudios.questlog.client.gui.screen.QuestlogScreen;
import org.infernalstudios.questlog.core.QuestManager;
import org.infernalstudios.questlog.core.quests.Quest;
import org.infernalstudios.questlog.mixin.client.AbstractContainerScreenAccessor;
import org.infernalstudios.questlog.util.texture.Blittable;
import org.infernalstudios.questlog.util.texture.Texture;
import org.jetbrains.annotations.NotNull;

public class QuestlogOpenButton implements Renderable, GuiEventListener, NarratableEntry {

    private static final Identifier TAB_ID = Questlog.id("textures/gui/questlog_tab.png");
    private static final Texture STOCK = new Texture(Questlog.id("textures/gui/questlog_button.png"), 64, 64, 96, 96, 256, 256);
    private static boolean hasTab() {
        return Minecraft.getInstance().getResourceManager().getResource(TAB_ID).isPresent();
    }
    private static final Texture TAB = new Texture(TAB_ID, 24, 26, 0, 0, 24, 26);
    private static final Identifier NORMAL = Identifier.withDefaultNamespace("textures/gui/sprites/recipe_book/button.png");
    private static final Identifier HIGHLIGHT = Identifier.withDefaultNamespace("textures/gui/sprites/recipe_book/button_highlighted.png");
    private static final Identifier BOOK = Identifier.withDefaultNamespace("textures/item/written_book.png");

    public static final Texture DEFAULT_BADGE = new Texture(
            QuestlogGuiSet.DEFAULT.peripheralLoc,
            16, 16, 8, 12, 256, 256
    );

    private final InventoryScreen parent;
    private final boolean matchingBooks;

    // Check once when building the inventory, never during rendering. A matching
    // silhouette lets the recipe button retain the pack's own drop shadow.
    private static boolean matchingBooks() {
        var resources = Minecraft.getInstance().getResourceManager();
        try (var greenStream = resources.open(Identifier.withDefaultNamespace("textures/item/knowledge_book.png"));
             var redStream = resources.open(BOOK);
             var green = NativeImage.read(greenStream);
             var red = NativeImage.read(redStream)) {
            if (green.getWidth() != 16 || green.getHeight() != 16 || red.getWidth() != 16 || red.getHeight() != 16) return false;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    if ((green.getPixel(x, y) >>> 24) != (red.getPixel(x, y) >>> 24)) return false;
                }
            }
            return true;
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
    }

    public QuestlogOpenButton(InventoryScreen parent) {
        this.parent = parent;
        this.matchingBooks = matchingBooks();
    }

    private int getX() {
        return Questlog.getConfig().button.x + (Questlog.getConfig().button.relativeToInventory ? ((AbstractContainerScreenAccessor) this.parent).getLeftPos() : 0) - 18;
    }

    private int getY() {
        return Questlog.getConfig().button.y + (Questlog.getConfig().button.relativeToInventory ? ((AbstractContainerScreenAccessor) this.parent).getTopPos() : 0) - 18;
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor ps, int mouseX, int mouseY, float partialTicks) {
        if (!Questlog.getConfig().button.enabled) return;

        int x = getX() + 22, y = getY() + 23;
        if (!hasTab()) {
            STOCK.blit(ps, getX(), getY());
        } else {
            TAB.blit(ps, x - 2, y - 4);
            // Use the active pack for both states, without shipping its images.
            Identifier skin = isMouseOver(mouseX, mouseY) ? HIGHLIGHT : NORMAL;
            ps.blit(RenderPipelines.GUI_TEXTURED, skin, x, y, 0, 0, 20, 18, 20, 18);
            if (!matchingBooks) {
                ps.blit(RenderPipelines.GUI_TEXTURED, skin, x + 2, y + 1, 1, 1, 16, 16, 1, 16, 20, 18);
            }
            ps.blit(RenderPipelines.GUI_TEXTURED, BOOK, x + 2, y + 1, 0, 0, 16, 16, 16, 16);
        }

        Quest notifyQuest = null;

        if (Questlog.getConfig().button.showBadge) {
            notifyQuest = QuestlogClientEvents.mostRecentNotificationQuest;

            if (notifyQuest == null && Minecraft.getInstance().player != null) {
                QuestManager manager = QuestlogClient.getLocal();
                if (manager != null) {
                    for (Quest quest : manager.getAllQuests()) {
                        if (quest.isCompleted() && !quest.isRewarded()) {
                            notifyQuest = quest;
                            break;
                        }
                    }
                }
            }

            if (notifyQuest != null) {
                Blittable badgeToRender = notifyQuest.getDisplay().getBadge();
                if (badgeToRender == null) {
                    badgeToRender = DEFAULT_BADGE;
                }

                float bobOffset = 0;
                if (Questlog.getConfig().button.bobbingBadge) {
                    float time = (Minecraft.getInstance().level != null ?
                            Minecraft.getInstance().level.getGameTime() + partialTicks :
                            System.currentTimeMillis() / 50.0F);

                    bobOffset = (float) Math.sin(time * 0.2F) * 1.5F;
                }

                ps.pose().pushMatrix();
                ps.pose().translate(0, bobOffset);

                badgeToRender.blit(ps, this.getX() + Questlog.getConfig().button.badgeX, this.getY() + Questlog.getConfig().button.badgeY);

                ps.pose().popMatrix();
            }
        }

        if (this.isMouseOver(mouseX, mouseY)) {
            if (notifyQuest != null) {
                ps.setTooltipForNextFrame(
                        Minecraft.getInstance().font,
                        Component.translatable("questlog.gui.open_notification", notifyQuest.getDisplay().getTitle()),
                        x + 20,
                        mouseY
                );
            } else {
                ps.setTooltipForNextFrame(Minecraft.getInstance().font, Component.translatable("questlog.gui.open"), x + 20, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent mouseEvent, boolean doubleClick) {
        double mouseX = mouseEvent.x(), mouseY = mouseEvent.y();
        int button = mouseEvent.button();
        if (!Questlog.getConfig().button.enabled) return false;

        if (button == 0 && this.isMouseOver(mouseX, mouseY)) {
            Minecraft.getInstance().setScreen(new QuestlogScreen(Minecraft.getInstance().screen));
            return true;
        }
        return false;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        if (!Questlog.getConfig().button.enabled) return false;

        int x = getX() + 22, y = getY() + 23;
        if (!hasTab()) return mouseX >= getX() + 18 && mouseX < getX() + 46
                && mouseY > getY() + 19 && mouseY <= getY() + 44;
        return mouseX >= x && mouseX < x + 20 && mouseY >= y && mouseY < y + 18;
    }

    @Override
    public boolean isFocused() {
        return false;
    }

    @Override
    public void setFocused(boolean var1) {
    }

    @Override
    public @NotNull NarrationPriority narrationPriority() {
        return NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput var1) {
        // NO-OP
    }
}
